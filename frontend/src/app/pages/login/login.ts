import { Component, inject, input, OnInit, signal } from '@angular/core';
import { TemaService } from '../../services/tema.service';
import { Router } from '@angular/router';
import { form, FormField, required } from '@angular/forms/signals';
import { ApiError } from '../../models/api-error';
import { AuthService } from '../../services/auth.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-login',
  imports: [FormField],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class Login implements OnInit {
  protected tema = inject(TemaService);

  private auth = inject(AuthService);
  private router = inject(Router);
  private notif = inject(NotificacionService);

  ngOnInit(): void {
    if (this.auth.sesionVigente()) {
      // Sesión con un rol sin estación asignada: se cierra para no quedar atrapado en /login
      if (this.auth.rutaInicialPorRol() === '/login') {
        this.auth.logout();
        return;
      }
      this.router.navigateByUrl(this.destino());
    }
  }

  // Modo de ingreso: 'pin' (predeterminado para personal) o 'password'
  modo = signal<'pin' | 'password'>('pin');

  // PIN táctil acumulado
  pin = signal<string>('');

  // Credenciales para login tradicional
  credenciales = signal({ username: '', password: '' });

  formLogin = form(this.credenciales, (c) => {
    required(c.username, { message: 'El usuario es obligatorio' });
    required(c.password, { message: 'La contraseña es obligatoria' });
  });

  returnUrl = input<string>();

  enviando = signal(false);
  error = signal<string | null>(null);

  // Presionar un número del teclado táctil
  presionarDigito(num: string): void {
    if (this.enviando()) return;
    if (this.pin().length < 4) {
      const nuevoPin = this.pin() + num;
      this.pin.set(nuevoPin);
      this.error.set(null);
      // Al completar los 4 dígitos, autentica automáticamente
      if (nuevoPin.length === 4) {
        this.ejecutarPinLogin(nuevoPin);
      }
    }
  }

  // Borrar último dígito ingresado
  borrarDigito(): void {
    if (this.enviando()) return;
    this.pin.update((p) => p.slice(0, -1));
    this.error.set(null);
  }

  // Limpiar PIN completo
  limpiarPin(): void {
    if (this.enviando()) return;
    this.pin.set('');
    this.error.set(null);
  }

  // Ejecuta la autenticación con PIN
  private ejecutarPinLogin(codigoPin: string): void {
    this.enviando.set(true);
    this.auth.pinLogin(codigoPin).subscribe({
      next: () => {
        this.notif.limpiar();
        this.router.navigateByUrl(this.destino());
      },
      error: (e) => {
        this.enviando.set(false);
        this.pin.set('');
        const api = e.error as ApiError | null;
        if (e.status === 401) {
          this.error.set(api?.message || 'PIN incorrecto o empleado inactivo.');
        } else if (e.status === 429) {
          this.error.set('Demasiados intentos fallidos. Terminal bloqueada por seguridad.');
        } else if (e.status === 0) {
          this.error.set('Sin conexión con el servidor.');
        } else {
          this.error.set('Error en la autenticación con PIN.');
        }
      },
    });
  }

  // Login tradicional con usuario y contraseña
  ingresar(event: Event): void {
    event.preventDefault();
    this.formLogin.username().markAsTouched();
    this.formLogin.password().markAsTouched();
    if (this.formLogin().invalid() || this.enviando()) return;

    this.enviando.set(true);
    const { username, password } = this.credenciales();
    this.auth.login(username, password).subscribe({
      next: () => {
        this.notif.limpiar();
        this.router.navigateByUrl(this.destino());
      },
      error: (e) => {
        this.enviando.set(false);
        const api = e.error as ApiError | null;
        if (e.status === 401) this.error.set(api?.message || 'Usuario o contraseña incorrectos.');
        else if (e.status === 400) this.error.set(Object.values(api?.fieldErrors ?? {}).join(' ') || 'Datos inválidos.');
        else if (e.status === 429) this.error.set('Demasiados intentos fallidos. Espera unos minutos.');
        else if (e.status === 0) this.error.set('Sin conexión con el servidor.');
        else this.error.set('No se pudo iniciar sesión.');
      },
    });
  }

  // returnUrl solo si es interna (evita open redirect) y el rol puede abrirla; si no, a la estación del rol
  private destino(): string {
    const r = this.returnUrl();
    if (r && r.startsWith('/') && !r.startsWith('//') && this.auth.puedeAccederARuta(r)) {
      return r;
    }
    return this.auth.rutaInicialPorRol();
  }
}