import { Logger } from '@nestjs/common';

export interface Configuration {
  port: number;
  mongoUri: string;
  rabbitUrl: string;
  eurekaUrl: string;
}

type Proprietes = Record<string, unknown>;

/** Remplace ${VARIABLE:defaut} comme le fait Spring : le config-server renvoie les valeurs brutes. */
export function resoudre(valeur: unknown, env: NodeJS.ProcessEnv = process.env): string {
  return String(valeur ?? '').replace(/\$\{([^:}]+)(?::([^}]*))?\}/g, (_, nom, defaut) => env[nom] ?? defaut ?? '');
}

/** Convertit la réponse du config-server ; la première source est prioritaire (ms-notifications.yml avant application.yml). */
export function lireConfiguration(
  reponse: { propertySources: { source: Proprietes }[] },
  env: NodeJS.ProcessEnv = process.env,
): Configuration {
  const sources = reponse.propertySources.map((p) => p.source);
  const lire = (cle: string, defaut?: string): string => {
    const source = sources.find((s) => s[cle] !== undefined);
    if (!source && defaut === undefined) {
      throw new Error(`Propriété absente du config-server : ${cle}`);
    }
    return resoudre(source ? source[cle] : defaut, env);
  };
  const utilisateur = encodeURIComponent(lire('spring.rabbitmq.username', 'guest'));
  const motDePasse = encodeURIComponent(lire('spring.rabbitmq.password', 'guest'));
  return {
    port: Number(lire('server.port')),
    mongoUri: lire('spring.data.mongodb.uri'),
    rabbitUrl: `amqp://${utilisateur}:${motDePasse}@${lire('spring.rabbitmq.host')}:${lire('spring.rabbitmq.port')}`,
    eurekaUrl: lire('eureka.client.service-url.defaultZone').replace(/\/$/, ''),
  };
}

/** Lit la configuration au démarrage, comme les services Spring. Réessaie si le config-server démarre en même temps. */
export async function chargerConfiguration(essais = 15): Promise<Configuration> {
  const url = `http://${process.env.CONFIG_HOST ?? 'localhost'}:8888/ms-notifications/default`;
  for (let i = 1; ; i++) {
    try {
      const reponse = await fetch(url, { signal: AbortSignal.timeout(5000) });
      if (!reponse.ok) {
        throw new Error(`HTTP ${reponse.status}`);
      }
      return lireConfiguration(await reponse.json());
    } catch (e) {
      if (i >= essais) {
        throw new Error(`Config-server injoignable (${url}) : ${(e as Error).message}`);
      }
      new Logger('Configuration').warn(`Config-server indisponible, nouvel essai (${i}/${essais})`);
      await new Promise((r) => setTimeout(r, 4000));
    }
  }
}
