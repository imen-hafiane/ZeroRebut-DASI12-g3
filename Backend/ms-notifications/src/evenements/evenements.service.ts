import { Injectable, Logger, OnApplicationShutdown } from '@nestjs/common';
import { AmqpConnectionManager, connect } from 'amqp-connection-manager';
import type { ConfirmChannel, ConsumeMessage } from 'amqplib';
import { createHash } from 'crypto';
import { HistoriqueService } from '../historique/historique.service';
import { NotificationsService } from '../notifications/notifications.service';
import { Donnees, notificationsPour } from './regles';

export const EXCHANGE = 'zerorebut.events';
export const FILE = 'ms-notifications.evenements';

/** Consomme tous les événements des autres microservices : historique + notifications. */
@Injectable()
export class EvenementsService implements OnApplicationShutdown {
  private readonly log = new Logger(EvenementsService.name);
  private connexion?: AmqpConnectionManager;

  constructor(
    private readonly notifications: NotificationsService,
    private readonly historique: HistoriqueService,
  ) {}

  /** La connexion se rétablit seule si RabbitMQ redémarre. */
  demarrer(url: string): void {
    this.connexion = connect([url]);
    this.connexion.on('connect', () => this.log.log('Connecté à RabbitMQ'));
    this.connexion.on('connectFailed', ({ err }) => this.log.warn(`RabbitMQ injoignable : ${err.message}`));
    this.connexion.createChannel({
      setup: async (canal: ConfirmChannel) => {
        await canal.assertExchange(EXCHANGE, 'topic', { durable: true });
        await canal.assertQueue(`${FILE}.erreurs`, { durable: true });
        await canal.assertQueue(FILE, {
          durable: true, deadLetterExchange: '', deadLetterRoutingKey: `${FILE}.erreurs`,
        });
        await canal.bindQueue(FILE, EXCHANGE, '#');
        await canal.prefetch(10);
        await canal.consume(FILE, (message) => void this.recevoir(canal, message));
      },
    });
  }

  async onApplicationShutdown(): Promise<void> {
    await this.connexion?.close();
  }

  private async recevoir(canal: ConfirmChannel, message: ConsumeMessage | null): Promise<void> {
    if (!message) {
      return;
    }
    const type = message.fields.routingKey;
    let donnees: Donnees;
    try {
      donnees = JSON.parse(message.content.toString('utf8'));
      if (typeof donnees !== 'object' || donnees === null || Array.isArray(donnees)) {
        throw new Error('un objet JSON est attendu');
      }
    } catch (e) {
      this.log.error(`Message ${type} illisible, envoyé dans ${FILE}.erreurs : ${(e as Error).message}`);
      canal.nack(message, false, false);
      return;
    }
    try {
      await this.traiter(type, donnees, message.content);
      canal.ack(message);
    } catch (e) {
      // MongoDB indisponible : le message retourne dans la file au lieu d'être perdu
      this.log.error(`Événement ${type} non enregistré, nouvel essai dans 5 s : ${(e as Error).message}`);
      setTimeout(() => {
        try {
          canal.nack(message, false, true);
        } catch {
          // Canal fermé entre-temps : RabbitMQ relivre le message de lui-même
        }
      }, 5000);
    }
  }

  async traiter(type: string, donnees: Donnees, contenu: Buffer): Promise<void> {
    const cle = createHash('sha256').update(`${type}\n`).update(contenu).digest('hex');
    await this.historique.tracer(cle, type, donnees);
    await this.notifications.creer(cle, type, notificationsPour(type, donnees));
  }
}
