import { CanMatchFn } from '@angular/router';

/**
 * Solo deja pasar /<pagina>/<seccion> cuando la sección existe (p. ej. /inventario/compras).
 * Una sección desconocida no hace match y cae en la redirección a la sección por defecto.
 */
export function seccionValida(secciones: readonly string[]): CanMatchFn {
  return (_route, segments) => segments.length === 1 && secciones.includes(segments[0].path);
}
