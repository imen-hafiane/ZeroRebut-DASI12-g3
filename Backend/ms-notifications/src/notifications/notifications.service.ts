import { Injectable, NotFoundException } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { isValidObjectId, Model } from 'mongoose';
import { ignorerDoublon } from '../commun/doublon';
import { Page, PaginationDto } from '../commun/pagination.dto';
import type { NotificationACreer } from '../evenements/regles';
import { Notification } from './notification.schema';

@Injectable()
export class NotificationsService {
  constructor(@InjectModel(Notification.name) private readonly notifications: Model<Notification>) {}

  /** Sans effet si la notification existe déjà pour cet événement. */
  async creer(cleEvenement: string, type: string, aCreer: NotificationACreer[]): Promise<void> {
    for (const n of aCreer) {
      await this.notifications.updateOne(
        { cleEvenement, destinataire: n.destinataire },
        { $setOnInsert: { type, titre: n.titre, message: n.message, lue: false, dateCreation: new Date() } },
        { upsert: true },
      ).catch(ignorerDoublon);
    }
  }

  async lister(destinataire: string, lue: boolean | undefined, { page, taille }: PaginationDto): Promise<Page<unknown>> {
    const filtre = lue === undefined ? { destinataire } : { destinataire, lue };
    const [contenu, total] = await Promise.all([
      this.notifications.find(filtre, { cleEvenement: 0 }).sort({ dateCreation: -1, _id: -1 })
        .skip(page * taille).limit(taille).lean(),
      this.notifications.countDocuments(filtre),
    ]);
    return { contenu, page, taille, total };
  }

  async compterNonLues(destinataire: string): Promise<{ nombre: number }> {
    return { nombre: await this.notifications.countDocuments({ destinataire, lue: false }) };
  }

  async marquerLue(id: string, destinataire: string) {
    const notification = isValidObjectId(id)
      ? await this.notifications
          .findOneAndUpdate({ _id: id, destinataire }, { $set: { lue: true } }, { returnDocument: 'after' })
          .lean()
      : null;
    if (!notification) {
      throw new NotFoundException('Notification introuvable');
    }
    const { cleEvenement: _, ...visible } = notification;
    return visible;
  }

  async marquerToutesLues(destinataire: string): Promise<{ modifiees: number }> {
    const resultat = await this.notifications.updateMany({ destinataire, lue: false }, { $set: { lue: true } });
    return { modifiees: resultat.modifiedCount };
  }

  async supprimer(id: string, destinataire: string): Promise<void> {
    const resultat = isValidObjectId(id) ? await this.notifications.deleteOne({ _id: id, destinataire }) : null;
    if (!resultat?.deletedCount) {
      throw new NotFoundException('Notification introuvable');
    }
  }
}
