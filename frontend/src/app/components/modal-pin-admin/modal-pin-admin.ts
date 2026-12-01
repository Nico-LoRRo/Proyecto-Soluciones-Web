import { Component, effect, HostListener, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

export interface ConfirmacionPin {
  motivo: string;
  pinAdmin: string;
}

/**
 * Modal reutilizable para acciones que exigen PIN de Administrador y motivo (anulaciones).
 * Comunicación entre componentes: el padre le pasa título, descripción y si está procesando
 * con input(); el modal valida el formulario y emite confirmar({ motivo, pinAdmin }) o cancelar()
 * con output(). El padre es quien llama al backend.
 */
@Component({
  selector: 'app-modal-pin-admin',
  imports: [FormsModule],
  templateUrl: './modal-pin-admin.html',
  styleUrl: './modal-pin-admin.css',
})
export class ModalPinAdmin {
  titulo = input.required<string>();
  descripcion = input<string | null>(null);
  textoConfirmar = input<string>('Confirmar');
  placeholderMotivo = input<string>('Ej. Cobro duplicado, error en el método de pago');
  procesando = input<boolean>(false);

  confirmar = output<ConfirmacionPin>();
  cancelar = output<void>();

  motivo = signal<string>('');
  pin = signal<string>('');
  error = signal<string | null>(null);

  private estabaProcesando = false;

  constructor() {
    // Si el backend rechazó el PIN (procesando pasa de true a false con el modal abierto), se limpia el PIN
    effect(() => {
      const procesando = this.procesando();
      if (this.estabaProcesando && !procesando) this.pin.set('');
      this.estabaProcesando = procesando;
    });
  }

  enviar(): void {
    if (this.procesando()) return;
    const motivo = this.motivo().trim();
    const pin = this.pin().trim();
    if (!motivo) {
      this.error.set('Escribe el motivo.');
      return;
    }
    if (!/^\d{4}$/.test(pin)) {
      this.error.set('El PIN de Administrador debe tener 4 dígitos.');
      return;
    }
    this.error.set(null);
    this.confirmar.emit({ motivo, pinAdmin: pin });
  }

  @HostListener('document:keydown.escape')
  cerrar(): void {
    if (!this.procesando()) this.cancelar.emit();
  }
}
