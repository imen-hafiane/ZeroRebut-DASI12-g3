import { Logger, ValidationPipe } from '@nestjs/common';
import { NestFactory } from '@nestjs/core';
import { DocumentBuilder, SwaggerModule } from '@nestjs/swagger';
import { AppModule } from './app.module';
import { chargerConfiguration } from './config/configuration';
import { EurekaService } from './eureka/eureka.service';
import { EvenementsService } from './evenements/evenements.service';

async function demarrer(): Promise<void> {
  const configuration = await chargerConfiguration();
  const app = await NestFactory.create(AppModule.avec(configuration));
  app.useGlobalPipes(new ValidationPipe({ transform: true, whitelist: true }));
  app.enableShutdownHooks();

  // Mêmes adresses que springdoc dans les autres services
  const document = SwaggerModule.createDocument(
    app,
    new DocumentBuilder().setTitle('MS7 · Notifications et historique').setVersion('1.0.0').build(),
  );
  SwaggerModule.setup('swagger-ui', app, document, { jsonDocumentUrl: 'v3/api-docs' });

  await app.listen(configuration.port);
  app.get(EvenementsService).demarrer(configuration.rabbitUrl);
  await app.get(EurekaService).demarrer(configuration.eurekaUrl, configuration.port);
  new Logger('MS7').log(`Démarré sur http://localhost:${configuration.port} (Swagger : /swagger-ui)`);
}

demarrer().catch((e: Error) => {
  new Logger('MS7').error(e.message);
  process.exit(1);
});
