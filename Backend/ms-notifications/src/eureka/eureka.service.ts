import { Injectable, Logger, OnApplicationShutdown } from '@nestjs/common';

const APPLICATION = 'MS-NOTIFICATIONS';

/** Inscription dans Eureka par son API REST : la gateway trouve ce service avec lb://ms-notifications. */
@Injectable()
export class EurekaService implements OnApplicationShutdown {
  private readonly log = new Logger(EurekaService.name);
  private readonly hote = process.env.INSTANCE_HOST ?? 'localhost';
  private minuterie?: NodeJS.Timeout;
  private inscrit = false;
  private url: string;
  private port: number;

  async demarrer(eurekaUrl: string, port: number): Promise<void> {
    this.port = port;
    this.url = `${eurekaUrl}/apps/${APPLICATION}`;
    await this.battre();
    this.minuterie = setInterval(() => void this.battre(), 30_000);
  }

  async onApplicationShutdown(): Promise<void> {
    clearInterval(this.minuterie);
    if (this.inscrit) {
      await this.appeler('DELETE', `/${this.instanceId}`).catch(() => undefined);
    }
  }

  private get instanceId(): string {
    return `${this.hote}:ms-notifications:${this.port}`;
  }

  /** Signal de vie toutes les 30 s ; se réinscrit si Eureka a redémarré (404). */
  private async battre(): Promise<void> {
    try {
      if (this.inscrit && (await this.appeler('PUT', `/${this.instanceId}`)) !== 404) {
        return;
      }
      const statut = await this.appeler('POST', '', this.instance());
      this.inscrit = statut === 204;
      this.log.log(this.inscrit ? 'Inscrit dans Eureka' : `Inscription refusée par Eureka : HTTP ${statut}`);
    } catch (e) {
      this.log.warn(`Eureka injoignable : ${(e as Error).message}`);
    }
  }

  private async appeler(method: string, chemin: string, corps?: unknown): Promise<number> {
    const reponse = await fetch(this.url + chemin, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: corps ? JSON.stringify(corps) : undefined,
      signal: AbortSignal.timeout(5000),
    });
    return reponse.status;
  }

  private instance() {
    const base = `http://${this.hote}:${this.port}`;
    return {
      instance: {
        instanceId: this.instanceId,
        hostName: this.hote,
        ipAddr: this.hote,
        app: APPLICATION,
        vipAddress: 'ms-notifications',
        secureVipAddress: 'ms-notifications',
        status: 'UP',
        port: { $: this.port, '@enabled': 'true' },
        securePort: { $: 443, '@enabled': 'false' },
        homePageUrl: base,
        statusPageUrl: `${base}/actuator/health`,
        healthCheckUrl: `${base}/actuator/health`,
        dataCenterInfo: { '@class': 'com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo', name: 'MyOwn' },
        leaseInfo: { renewalIntervalInSecs: 30, durationInSecs: 90 },
      },
    };
  }
}
