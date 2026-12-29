import { lireConfiguration, resoudre } from '../src/config/configuration';
import { exigerAdmin, lireUtilisateur } from '../src/commun/utilisateur';

const reponse = {
  propertySources: [
    { source: { 'server.port': 8087, 'spring.data.mongodb.uri': 'mongodb://${MONGO_HOST:localhost}:${MONGO_PORT:27017}/db' } },
    {
      source: {
        'server.port': 1,
        'spring.rabbitmq.host': '${RABBITMQ_HOST:localhost}',
        'spring.rabbitmq.port': '${RABBITMQ_PORT:5672}',
        'eureka.client.service-url.defaultZone': 'http://${EUREKA_HOST:localhost}:8761/eureka/',
      },
    },
  ],
};

describe('configuration du config-server', () => {
  it('résout les variables et respecte la priorité des sources', () => {
    expect(lireConfiguration(reponse, { MONGO_HOST: 'mongo' })).toEqual({
      port: 8087,
      mongoUri: 'mongodb://mongo:27017/db',
      rabbitUrl: 'amqp://guest:guest@localhost:5672',
      eurekaUrl: 'http://localhost:8761/eureka',
    });
  });

  it('accepte une valeur par défaut vide', () => {
    expect(resoudre('${MOT_DE_PASSE:}', {})).toBe('');
  });
});

describe('identité transmise par la gateway', () => {
  it('refuse une requête sans utilisateur', () => {
    expect(() => lireUtilisateur({})).toThrow('non authentifié');
  });

  it("réserve l'historique aux administrateurs", () => {
    expect(() => exigerAdmin({ 'x-user-id': 'u', 'x-user-roles': 'ROLE_COMMERCANT' })).toThrow('administrateurs');
    expect(exigerAdmin({ 'x-user-id': 'u', 'x-user-roles': 'ROLE_ADMIN' })).toBe('u');
  });
});
