import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { NotificacionService } from '../services/notificacion.service';

// Portero de seguridad: solo permite el acceso a usuarios con rol ROLE_ADMIN
export const adminGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.sesionVigente()) {
    return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
  }
  if (auth.esAdmin()) {
    return true;
  }
  // Con sesión pero sin rol Admin: a su estación de trabajo (no a /dashboard, que también es solo Admin)
  inject(NotificacionService).mostrar('Ese módulo es exclusivo del Administrador.');
  return router.createUrlTree([auth.rutaInicialPorRol()]);
};
