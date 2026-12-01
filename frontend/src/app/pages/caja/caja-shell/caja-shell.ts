import { Component } from '@angular/core';
import { IsActiveMatchOptions, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

/**
 * Contenedor de Caja con rutas hijas: /caja (Cobrar), /caja/comprobantes y /caja/turnos.
 * Solo dibuja la sub-navegación y el <router-outlet>; cada vista es un componente propio.
 */
@Component({
  selector: 'app-caja-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './caja-shell.html',
  styleUrl: './caja-shell.css',
})
export class CajaShell {
  // "Cobrar" se marca solo en /caja exacto, aunque traiga ?mesaId=
  protected readonly soloCobrar: IsActiveMatchOptions = {
    paths: 'exact',
    queryParams: 'ignored',
    fragment: 'ignored',
    matrixParams: 'ignored',
  };
}
