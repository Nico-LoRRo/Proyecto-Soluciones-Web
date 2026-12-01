import { TestBed } from '@angular/core/testing';
import { TemaService } from './tema.service';

describe('TemaService (modo claro / oscuro)', () => {
  function crear(): TemaService {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({});
    const s = TestBed.inject(TemaService);
    TestBed.flushEffects();
    return s;
  }

  afterEach(() => {
    localStorage.clear();
    delete document.documentElement.dataset['theme'];
  });

  it('respeta el tema guardado y lo aplica en <html data-theme>', () => {
    localStorage.setItem('tema', 'oscuro');
    const s = crear();
    expect(s.tema()).toBe('oscuro');
    expect(document.documentElement.dataset['theme']).toBe('dark');
  });

  it('alternar cambia el tema, lo aplica y lo recuerda', () => {
    localStorage.setItem('tema', 'claro');
    const s = crear();
    expect(document.documentElement.dataset['theme']).toBe('light');

    s.alternar();
    TestBed.flushEffects();
    expect(s.esOscuro()).toBe(true);
    expect(document.documentElement.dataset['theme']).toBe('dark');
    expect(localStorage.getItem('tema')).toBe('oscuro');

    s.alternar();
    TestBed.flushEffects();
    expect(s.tema()).toBe('claro');
    expect(localStorage.getItem('tema')).toBe('claro');
  });

  it('ignora valores guardados inválidos', () => {
    localStorage.setItem('tema', 'azul');
    const s = crear();
    expect(['claro', 'oscuro']).toContain(s.tema());
  });
});
