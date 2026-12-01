import { computed, Injectable, signal } from '@angular/core';

export type TipoNotificacion = 'exito' | 'error' | 'aviso';

const AUTO_CIERRE_MS = 4500;

// Palabras clave para inferir el color del toast cuando no se indica el tipo
const PATRON_ERROR = /error|no se pudo|no se puede|no tienes|denegad|demasiados|insuficiente|bloquead|sin conexi[oó]n|incorrect|obligatori|inv[aá]lid|requiere|agotado/i;
const PATRON_EXITO = /con [eé]xito|abiert[ao]|cerrad[ao]|actualizad|registrad|cread|habilitad|reactivad|entregad|cobrad/i;

export function inferirTipo(texto: string | null): TipoNotificacion {
  if (!texto) return 'aviso';
  const t = texto.trim();
  if (t.startsWith('✓') || t.startsWith('🚀')) return 'exito';
  if (PATRON_ERROR.test(t)) return 'error';
  if (PATRON_EXITO.test(t)) return 'exito';
  return 'aviso';
}

// Mensaje global mostrado como toast flotante (éxitos, errores y avisos)
@Injectable({
  providedIn: 'root'
})
export class NotificacionService {
  readonly mensaje = signal<string | null>(null);

  // Tipo explícito opcional; si no se indica, se infiere del texto
  private readonly tipoForzado = signal<TipoNotificacion | null>(null);
  readonly tipo = computed<TipoNotificacion>(() => this.tipoForzado() ?? inferirTipo(this.mensaje()));

  private temporizador: ReturnType<typeof setTimeout> | null = null;

  // Publica un mensaje (firma compatible: el tipo es opcional) y lo oculta solo tras 4,5 s
  mostrar(texto: string, tipo?: TipoNotificacion): void {
    this.tipoForzado.set(tipo ?? null);
    this.mensaje.set(texto);
    if (this.temporizador) clearTimeout(this.temporizador);
    this.temporizador = setTimeout(() => {
      // Solo se oculta si sigue siendo el mismo mensaje (uno nuevo reinicia el contador)
      if (this.mensaje() === texto) this.mensaje.set(null);
      this.temporizador = null;
    }, AUTO_CIERRE_MS);
  }

  // Oculta el toast
  limpiar(): void {
    if (this.temporizador) {
      clearTimeout(this.temporizador);
      this.temporizador = null;
    }
    this.mensaje.set(null);
  }
}
