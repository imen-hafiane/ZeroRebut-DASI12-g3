import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { HydratedDocument } from 'mongoose';

@Schema({ collection: 'notifications', versionKey: false })
export class Notification {
  /** Identifiant Keycloak (sub) de l'utilisateur. */
  @Prop({ required: true })
  destinataire: string;

  @Prop({ required: true })
  type: string;

  @Prop({ required: true })
  titre: string;

  @Prop({ required: true })
  message: string;

  @Prop({ default: false })
  lue: boolean;

  @Prop({ required: true })
  dateCreation: Date;

  /** Empreinte de l'événement d'origine : évite les doublons si RabbitMQ livre deux fois le message. */
  @Prop({ required: true })
  cleEvenement: string;
}

export type NotificationDocument = HydratedDocument<Notification>;
export const NotificationSchema = SchemaFactory.createForClass(Notification);
NotificationSchema.index({ cleEvenement: 1, destinataire: 1 }, { unique: true });
NotificationSchema.index({ destinataire: 1, dateCreation: -1 });
