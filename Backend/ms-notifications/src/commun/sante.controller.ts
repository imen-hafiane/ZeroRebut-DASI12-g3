import { Controller, Get, ServiceUnavailableException } from '@nestjs/common';
import { InjectConnection } from '@nestjs/mongoose';
import { ApiTags } from '@nestjs/swagger';
import { Connection, ConnectionStates } from 'mongoose';

@ApiTags('Santé')
@Controller('actuator')
export class SanteController {
  constructor(@InjectConnection() private readonly mongo: Connection) {}

  @Get('health')
  sante() {
    if (this.mongo.readyState !== ConnectionStates.connected) {
      throw new ServiceUnavailableException({ status: 'DOWN', mongo: 'DOWN' });
    }
    return { status: 'UP' };
  }
}
