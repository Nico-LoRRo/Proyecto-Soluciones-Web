// ng generate guard guards/auth
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

// Portero de ruta: sin sesión vigente redirige a /login?returnUrl=... (la seguridad real sigue en el backend)
export const authGuard: CanActivateFn = (_route, state) => {
  if (inject(AuthService).sesionVigente()) return true;
  return inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};
