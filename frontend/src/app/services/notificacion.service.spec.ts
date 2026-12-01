import { inferirTipo, NotificacionService } from './notificacion.service';

describe('NotificacionService (toast flotante)', () => {
  afterEach(() => vi.useRealTimers());

  it('infiere el color del toast a partir de los mensajes reales de la app', () => {
    expect(inferirTipo('✓ Cobro procesado. Comprobante B001-00000003 emitido.')).toBe('exito');
    expect(inferirTipo('🚀 Comanda #2 enviada a Barra/Cocina con éxito (Mesa 01).')).toBe('exito');
    expect(inferirTipo('Caja abierta con fondo inicial de S/ 200.00.')).toBe('exito');
    expect(inferirTipo('Turno cerrado con éxito. Sin diferencia (Cuadre Exacto).')).toBe('exito');
    expect(inferirTipo('Error al sincronizar las mesas del salón.')).toBe('error');
    expect(inferirTipo('No se pudo registrar la entrega.')).toBe('error');
    expect(inferirTipo('Stock insuficiente de Corona (disponible: 2).')).toBe('error');
    expect(inferirTipo('Acceso denegado: no tienes permiso para esta acción.')).toBe('error');
    expect(inferirTipo('No se puede eliminar el proveedor porque tiene compras registradas')).toBe('error');
    expect(inferirTipo('Demasiados PIN de administrador incorrectos. Intenta de nuevo más tarde')).toBe('error');
    expect(inferirTipo('Selecciona una mesa destino antes de enviar la comanda.')).toBe('aviso');
    expect(inferirTipo(null)).toBe('aviso');
  });

  it('mantiene la firma mostrar(texto) y permite forzar el tipo', () => {
    const s = new NotificacionService();
    s.mostrar('Mensaje neutro');
    expect(s.mensaje()).toBe('Mensaje neutro');
    expect(s.tipo()).toBe('aviso');
    s.mostrar('Mensaje neutro', 'error');
    expect(s.tipo()).toBe('error');
    s.limpiar();
    expect(s.mensaje()).toBeNull();
  });

  it('se oculta solo a los 4,5 s y un mensaje nuevo reinicia el contador', () => {
    vi.useFakeTimers();
    const s = new NotificacionService();
    s.mostrar('Primero');
    vi.advanceTimersByTime(3000);
    s.mostrar('Segundo');
    vi.advanceTimersByTime(3000);
    expect(s.mensaje()).toBe('Segundo'); // el primer temporizador no lo borró
    vi.advanceTimersByTime(1600);
    expect(s.mensaje()).toBeNull();
  });
});
