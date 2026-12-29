import { Injectable } from '@nestjs/common';
import { InjectModel } from '@nestjs/mongoose';
import { Model } from 'mongoose';
import { ignorerDoublon } from '../commun/doublon';
import { Page, PaginationDto } from '../commun/pagination.dto';
import { Historique } from './historique.schema';

@Injectable()
export class HistoriqueService {
  constructor(@InjectModel(Historique.name) private readonly historique: Model<Historique>) {}

  async tracer(cleEvenement: string, type: string, donnees: Record<string, unknown>): Promise<void> {
    await this.historique.updateOne(
      { cleEvenement },
      { $setOnInsert: { type, donnees, dateReception: new Date() } },
      { upsert: true },
    ).catch(ignorerDoublon);
  }

  async lister(type: string | undefined, { page, taille }: PaginationDto): Promise<Page<unknown>> {
    const filtre = type ? { type } : {};
    const [contenu, total] = await Promise.all([
      this.historique.find(filtre, { cleEvenement: 0 }).sort({ dateReception: -1, _id: -1 })
        .skip(page * taille).limit(taille).lean(),
      this.historique.countDocuments(filtre),
    ]);
    return { contenu, page, taille, total };
  }
}
