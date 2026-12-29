import { registerLocaleData } from '@angular/common';
import fr from '@angular/common/locales/fr';
import { bootstrapApplication } from '@angular/platform-browser';
import { App } from './app/app';
import { appConfig } from './app/app.config';

registerLocaleData(fr);
bootstrapApplication(App, appConfig).catch((err) => console.error(err));
