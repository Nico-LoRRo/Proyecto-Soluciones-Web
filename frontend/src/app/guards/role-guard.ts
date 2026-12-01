import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { NotificacionService } from '../services/notificacion.service';

// Portero RBAC parametrizable por lista de roles autorizados
export function roleGuard(rolesPermitidos: string[]): CanActivateFn {
  return (_route, state) => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const notif = inject(NotificacionService);

    if (!auth.sesionVigente()) {
      // returnUrl: tras el login vuelve aquí (login.ts lo valida con puedeAccederARuta)
      return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
    }
    const rol = auth.rolActual();
    if (rol && rolesPermitidos.includes(rol)) {
      return true;
    }
    notif.mostrar('No tienes permisos en tu rol actual para ingresar a ese módulo.');
    // A la estación del propio rol (nunca a /dashboard: solo el Admin puede abrirlo y causaría un bucle)
    return router.createUrlTree([auth.rutaInicialPorRol()]);
  };
}
