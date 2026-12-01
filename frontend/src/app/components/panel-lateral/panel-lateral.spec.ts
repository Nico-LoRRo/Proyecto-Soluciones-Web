import { TestBed } from '@angular/core/testing';
import { PanelLateral } from './panel-lateral';

describe('PanelLateral (componente reutilizable)', () => {
  function crear(abierto: boolean) {
    TestBed.configureTestingModule({ imports: [PanelLateral] });
    const fixture = TestBed.createComponent(PanelLateral);
    fixture.componentRef.setInput('abierto', abierto);
    fixture.componentRef.setInput('titulo', 'B001-00000007');
    fixture.componentRef.setInput('subtitulo', 'Boleta de Venta Electrónica');
    fixture.detectChanges();
    let cierres = 0;
    fixture.componentInstance.cerrar.subscribe(() => cierres++);
    return { fixture, el: fixture.nativeElement as HTMLElement, cierres: () => cierres };
  }

  it('cerrado no dibuja nada', () => {
    const { el } = crear(false);
    expect(el.querySelector('.panel-lateral')).toBeNull();
  });

  it('abierto muestra el título y subtítulo recibidos por input()', () => {
    const { el } = crear(true);
    expect(el.querySelector('h3')?.textContent).toContain('B001-00000007');
    expect(el.querySelector('.panel-subtitulo')?.textContent).toContain('Boleta');
  });

  it('emite cerrar con el botón ×, con clic en el fondo y con Escape', () => {
    const { el, cierres } = crear(true);
    (el.querySelector('.panel-cerrar') as HTMLButtonElement).click();
    (el.querySelector('.panel-fondo') as HTMLElement).click();
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
    expect(cierres()).toBe(3);
  });

  it('cerrado ignora la tecla Escape', () => {
    const { cierres } = crear(false);
    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
    expect(cierres()).toBe(0);
  });
});
