import { Component, HostListener, input, output } from '@angular/core';

/**
 * Panel lateral deslizante (drawer) reutilizable.
 * Comunicación entre componentes: el padre decide si está abierto y su título con input(),
 * y el panel le avisa con output() cuando el usuario quiere cerrarlo (×, clic fuera o Escape).
 * El contenido va por proyección: <ng-content> para el cuerpo y [pie] para los botones.
 */
@Component({
  selector: 'app-panel-lateral',
  templateUrl: './panel-lateral.html',
  styleUrl: './panel-lateral.css',
})
export class PanelLateral {
  abierto = input<boolean>(false);
  titulo = input<string>('');
  subtitulo = input<string | null>(null);
  ancho = input<string>('440px');

  cerrar = output<void>();

  @HostListener('document:keydown.escape')
  alPresionarEscape(): void {
    if (this.abierto()) this.cerrar.emit();
  }
}
