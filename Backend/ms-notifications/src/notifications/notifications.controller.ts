import { Controller, Delete, Get, HttpCode, Param, Put, Query } from '@nestjs/common';
import { ApiOperation, ApiPropertyOptional, ApiTags } from '@nestjs/swagger';
import { Transform } from 'class-transformer';
import { IsBoolean, IsOptional } from 'class-validator';
import { PaginationDto } from '../commun/pagination.dto';
import { UtilisateurCourant } from '../commun/utilisateur';
import { NotificationsService } from './notifications.service';

class RechercheDto extends PaginationDto {
  @ApiPropertyOptional({ description: 'Filtrer sur les notifications lues ou non lues' })
  @IsOptional()
  @Transform(({ value }) => (value === 'true' ? true : value === 'false' ? false : value))
  @IsBoolean()
  lue?: boolean;
}

@ApiTags('Notifications')
@Controller('api/notifications')
export class NotificationsController {
  constructor(private readonly service: NotificationsService) {}

  @Get()
  @ApiOperation({ summary: 'Mes notifications, de la plus récente à la plus ancienne' })
  lister(@UtilisateurCourant() utilisateur: string, @Query() recherche: RechercheDto) {
    return this.service.lister(utilisateur, recherche.lue, recherche);
  }

  @Get('non-lues/nombre')
  @ApiOperation({ summary: 'Nombre de notifications non lues (badge du front)' })
  compter(@UtilisateurCourant() utilisateur: string) {
    return this.service.compterNonLues(utilisateur);
  }

  @Put('lues')
  @ApiOperation({ summary: 'Marquer toutes mes notifications comme lues' })
  toutLire(@UtilisateurCourant() utilisateur: string) {
    return this.service.marquerToutesLues(utilisateur);
  }

  @Put(':id/lue')
  @ApiOperation({ summary: 'Marquer une notification comme lue' })
  lire(@UtilisateurCourant() utilisateur: string, @Param('id') id: string) {
    return this.service.marquerLue(id, utilisateur);
  }

  @Delete(':id')
  @HttpCode(204)
  @ApiOperation({ summary: 'Supprimer une de mes notifications' })
  supprimer(@UtilisateurCourant() utilisateur: string, @Param('id') id: string) {
    return this.service.supprimer(id, utilisateur);
  }
}
