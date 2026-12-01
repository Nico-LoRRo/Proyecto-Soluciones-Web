// ng new frontend09 --style=css --routing --ssr=false --skip-git --skip-tests --ai-config=none --defaults
import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';

// Arranca la aplicación con la configuración de providers
bootstrapApplication(App, appConfig).catch((err) => console.error(err));
