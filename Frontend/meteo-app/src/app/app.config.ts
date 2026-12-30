
import {
  ApplicationConfig,
  provideBrowserGlobalErrorListeners,
  provideAppInitializer,
  inject
} from '@angular/core';

import { provideRouter } from '@angular/router';

import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import { routes } from './app.routes';
import { AuthService } from './services/auth';
import { ProfileService } from './services/profile';
import { authInterceptor } from './interceptors/auth-interceptor';

export const appConfig: ApplicationConfig = {

  providers: [

    provideBrowserGlobalErrorListeners(),

    provideRouter(routes),

    provideHttpClient(
      withInterceptors([authInterceptor])
    ),

    provideAppInitializer(async () => {

      const authService = inject(AuthService);
      const profileService = inject(ProfileService);

      const authenticated = await authService.init();

      if (authenticated) {
        await profileService.synchroniser();
      }

    })

  ]
};
