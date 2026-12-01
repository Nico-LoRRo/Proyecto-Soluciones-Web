import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { environment } from '../../environments/environment';
import { AuthService } from '../services/auth.service';
import { NotificacionService } from '../services/notificacion.service';
import { authInterceptor } from './auth-interceptor';
import { errorInterceptor } from './error-interceptor';

describe('interceptores', () => {
  let client: HttpClient;
  let http: HttpTestingController;
  let notif: NotificacionService;
  const router = { url: '/mesas', navigate: vi.fn() };
  const auth = { token: vi.fn(), logout: vi.fn() };

  beforeEach(() => {
    router.navigate.mockClear();
    auth.logout.mockClear();
    auth.token.mockReturnValue(null);
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor, errorInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: auth },
        { provide: Router, useValue: router },
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
    notif = TestBed.inject(NotificacionService);
  });

  afterEach(() => http.verify());

  it('agrega Authorization: Bearer a la API propia', () => {
    auth.token.mockReturnValue('abc.def.ghi');
    client.get(`${environment.apiUrl}/v1/productos`).subscribe();
    const req = http.expectOne(`${environment.apiUrl}/v1/productos`);
    expect(req.request.headers.get('Authorization')).toBe('Bearer abc.def.ghi');
    req.flush([]);
  });

  it('no agrega el token a URLs de terceros', () => {
    auth.token.mockReturnValue('abc.def.ghi');
    client.get('https://otro.com/datos').subscribe();
    const req = http.expectOne('https://otro.com/datos');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
  });

  it('401 cierra sesión, avisa y redirige a login con returnUrl', () => {
    client.get(`${environment.apiUrl}/v1/mesas`).subscribe({ error: () => {} });
    http.expectOne(`${environment.apiUrl}/v1/mesas`).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(auth.logout).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/mesas' } });
    expect(notif.mensaje()).toContain('sesión');
  });

  it('401 del propio login no cierra sesión ni redirige', () => {
    client.post(`${environment.apiUrl}/auth/login`, {}).subscribe({ error: () => {} });
    http.expectOne(`${environment.apiUrl}/auth/login`).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(auth.logout).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('401 al validar PIN de administrador en /anular o /cancelar no cierra sesión', () => {
    client.post(`${environment.apiUrl}/v1/pedidos/detalles/1/anular`, {}).subscribe({ error: () => {} });
    http.expectOne(`${environment.apiUrl}/v1/pedidos/detalles/1/anular`).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(auth.logout).not.toHaveBeenCalled();
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('403 muestra acceso denegado', () => {
    client.delete(`${environment.apiUrl}/v1/mesas/1`).subscribe({ error: () => {} });
    http.expectOne(`${environment.apiUrl}/v1/mesas/1`).flush({}, { status: 403, statusText: 'Forbidden' });
    expect(notif.mensaje()).toContain('Acceso denegado');
  });

  it('500 muestra error del servidor', () => {
    client.get(`${environment.apiUrl}/v1/productos`).subscribe({ error: () => {} });
    http.expectOne(`${environment.apiUrl}/v1/productos`).flush({}, { status: 500, statusText: 'Server Error' });
    expect(notif.mensaje()).toContain('servidor');
  });

  it('status 0 (red/CORS) muestra mensaje de conexión', () => {
    client.get(`${environment.apiUrl}/v1/productos`).subscribe({ error: () => {} });
    http.expectOne(`${environment.apiUrl}/v1/productos`).error(new ProgressEvent('error'));
    expect(notif.mensaje()).toContain('CORS');
  });
});