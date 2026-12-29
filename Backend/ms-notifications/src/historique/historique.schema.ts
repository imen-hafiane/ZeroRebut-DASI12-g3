import { Prop, Schema, SchemaFactory } from '@nestjs/mongoose';
import { Schema as MongooseSchema } from 'mongoose';

/** Trace de tous les événements échangés entre microservices. */
@Schema({ collection: 'historique', versionKey: false })
export class Historique {
  @Prop({ required: true, unique: true })
  cleEvenement: string;

  @Prop({ required: true, index: true })
  type: string;

  /** Contenu libre : chaque événement a sa propre structure. */
  @Prop({ type: MongooseSchema.Types.Mixed })
  donnees: Record<string, unknown>;

  @Prop({ required: true, index: true })
  dateReception: Date;
}

export const HistoriqueSchema = SchemaFactory.createForClass(Historique);
