import { Controller, Get, Query } from '@nestjs/common';
import { ApiOperation, ApiPropertyOptional, ApiTags } from '@nestjs/swagger';
import { IsOptional, IsString } from 'class-validator';
import { PaginationDto } from '../commun/pagination.dto';
import { Administrateur } from '../commun/utilisateur';
import { HistoriqueService } from './historique.service';

class RechercheHistoriqueDto extends PaginationDto {
  @ApiPropertyOptional({ example: 'ReservationConfirmee' })
  @IsOptional() @IsString()
  type?: string;
}

@ApiTags('Historique')
@Controller('api/historique')
export class HistoriqueController {
  constructor(private readonly service: HistoriqueService) {}

  @Get()
  @ApiOperation({ summary: 'Événements échangés entre les microservices (ADMIN)' })
  lister(@Administrateur() _admin: string, @Query() recherche: RechercheHistoriqueDto) {
    return this.service.lister(recherche.type, recherche);
  }
}
