import { TestBed } from '@angular/core/testing';
import { ConfirmacionPin, ModalPinAdmin } from './modal-pin-admin';

describe('ModalPinAdmin (componente reutilizable)', () => {
  function crear(procesando = false) {
    TestBed.configureTestingModule({ imports: [ModalPinAdmin] });
    const fixture = TestBed.createComponent(ModalPinAdmin);
    fixture.componentRef.setInput('titulo', 'Anular Boleta');
    fixture.componentRef.setInput('descripcion', 'B001-00000007 · S/ 24.00');
    fixture.componentRef.setInput('procesando', procesando);
    fixture.detectChanges();
    const emitidos: ConfirmacionPin[] = [];
    let cancelado = 0;
    fixture.componentInstance.confirmar.subscribe((d) => emitidos.push(d));
    fixture.componentInstance.cancelar.subscribe(() => cancelado++);
    return { fixture, c: fixture.componentInstance, emitidos, cancelado: () => cancelado };
  }

  it('muestra el título y la descripción que recibe por input()', () => {
    const { fixture } = crear();
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texto).toContain('Anular Boleta');
    expect(texto).toContain('B001-00000007');
  });

  it('no emite confirmar sin motivo o con PIN inválido', () => {
    const { c, emitidos } = crear();
    c.enviar();
    expect(c.error()).toContain('motivo');
    c.motivo.set('Cobro duplicado');
    c.pin.set('12');
    c.enviar();
    expect(c.error()).toContain('4 dígitos');
    expect(emitidos.length).toBe(0);
  });

  it('emite confirmar con motivo y PIN limpios', () => {
    const { c, emitidos } = crear();
    c.motivo.set('  Cobro duplicado ');
    c.pin.set('1111');
    c.enviar();
    expect(emitidos).toEqual([{ motivo: 'Cobro duplicado', pinAdmin: '1111' }]);
    expect(c.error()).toBeNull();
  });

  it('mientras procesa no se puede enviar ni cancelar; al terminar con error limpia el PIN', () => {
    const { fixture, c, emitidos, cancelado } = crear(true);
    c.motivo.set('Cobro duplicado');
    c.pin.set('9999');
    c.enviar();
    c.cerrar();
    expect(emitidos.length).toBe(0);
    expect(cancelado()).toBe(0);

    fixture.componentRef.setInput('procesando', false);
    fixture.detectChanges();
    expect(c.pin()).toBe('');
    expect(c.motivo()).toBe('Cobro duplicado');

    c.cerrar();
    expect(cancelado()).toBe(1);
  });
});
