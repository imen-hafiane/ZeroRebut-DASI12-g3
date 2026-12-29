import { DynamicModule, Module } from '@nestjs/common';
import { MongooseModule } from '@nestjs/mongoose';
import { SanteController } from './commun/sante.controller';
import type { Configuration } from './config/configuration';
import { EurekaService } from './eureka/eureka.service';
import { EvenementsService } from './evenements/evenements.service';
import { HistoriqueController } from './historique/historique.controller';
import { Historique, HistoriqueSchema } from './historique/historique.schema';
import { HistoriqueService } from './historique/historique.service';
import { Notification, NotificationSchema } from './notifications/notification.schema';
import { NotificationsController } from './notifications/notifications.controller';
import { NotificationsService } from './notifications/notifications.service';

@Module({})
export class AppModule {
  static avec(configuration: Configuration): DynamicModule {
    return {
      module: AppModule,
      imports: [
        MongooseModule.forRoot(configuration.mongoUri, { serverSelectionTimeoutMS: 5000 }),
        MongooseModule.forFeature([
          { name: Notification.name, schema: NotificationSchema },
          { name: Historique.name, schema: HistoriqueSchema },
        ]),
      ],
      controllers: [NotificationsController, HistoriqueController, SanteController],
      providers: [NotificationsService, HistoriqueService, EvenementsService, EurekaService],
    };
  }
}
