# Plan de Rediseño Visual y UX por Fases — JaranaBar Frontend (SOLO DISEÑO)

> **Regla absoluta:** Este plan es **100% visual, de maquetación y usabilidad**.
> **NO modificar** backend Java, servicios HTTP, guards, rutas de negocio, contratos JSON ni lógica de signals/validaciones en TypeScript (salvo lo estrictamente mínimo en `NotificacionService` para tipo/auto-cierre del toast y en `app.ts`/`app.html` para ocultar la barra superior en `/login`).
> **Mantener intactos** todos los `@if`, `(click)`, `[ngModel]`, `(ngModelChange)`, `track`, `routerLink` y pruebas unitarias existentes.

---

## Diagnóstico Visual Actual (Problemas detectados en vivo)

1. **Modales rotos en 4 módulos (`Caja`, `Pedidos`, `Inventario`, `Personal`):**
   - `.modal-overlay` y `.modal-contenido` solo existen en `mesas.css`, no en `styles.css`. Como los estilos de componentes en Angular están encapsulados (`Emulated`), todos los modales fuera de `Mesas` se renderizan en flujo normal **al final de la página** obligando a hacer scroll.
2. **Mensajes/Alertas intrusivos (`NotificacionService` + `.banner`):**
   - El banner actual es una franja fija color ámbar de ancho completo que empuja toda la app hacia abajo tanto para éxitos (*"Caja abierta"*) como para errores. Debe convertirse en un **Toast flotante** (`position: fixed`) arriba a la derecha con semáforo de color (éxito verde, error rojo, aviso ámbar) y auto-cierre.
3. **Navbar con contraste pobre en enlaces inactivos:**
   - En `styles.css`, `.barra a` tiene color `#dbeafe` pero en la práctica visual los enlaces sin foco pierden legibilidad sobre el degradado `#1e3a8a → #1d4ed8` (especialmente iconos emoji + texto en pantallas de 1280px–1366px). Además, la barra superior aparece también en `/login` mostrando un botón redundante *"Ingresar al Sistema"* y envolviendo el login dentro de un `<main>` blanco gigante.
4. **Login encajonado y con scroll vertical:**
   - La tarjeta de login está dentro de `<main>` (doble borde/doble caja blanca), con un teclado táctil plano y las credenciales demo ocupando mucha altura al final.
5. **Descuadres y falta de jerarquía en `Pedidos` y `Caja`:**
   - En `Pedidos`: la barra superior (`Mesa`, `Modo Sin Mesa`, `Buscar`) queda desalineada; el panel derecho (`Comanda Actual`) no es `sticky`; todas las tarjetas de productos se ven idénticas con un botón azul pesado.
   - En `Caja`, `Inventario` y `Personal`: hay estilos `inline` (`style="..."`) sueltos en HTML que rompen la consistencia visual.

---

## Fase 1 — Sistema Global: Modales Flotantes, Toast Moderno, Navbar Nítido y Layout sin Doble Caja

> **Objetivo:** Corregir de raíz los 3 problemas transversales que afectan a toda la aplicación sin tocar lógica de negocio.

### 1.1 Modales globales en `App/frontend/src/styles.css`
- Agregar al final de `styles.css` (antes de `@media print`) las clases globales:
  - `.modal-overlay`: `position: fixed; inset: 0; z-index: 1000; background: rgba(15, 23, 42, 0.58); backdrop-filter: blur(4px); display: flex; align-items: center; justify-content: center; padding: 1rem; overflow-y: auto; animation: fadeIn 0.15s ease-out;`
  - `.modal-contenido`: `background: var(--bg-superficie); width: 100%; max-width: 480px; max-height: 90vh; overflow-y: auto; border-radius: var(--radio-lg); padding: 1.5rem 1.75rem; box-shadow: 0 20px 40px -10px rgba(15, 23, 42, 0.35); border: 1px solid var(--color-borde-suave); animation: slideUp 0.18s ease-out;`
  - `.modal-contenido.modal-ancho`: `max-width: 680px;`
  - `.modal-contenido.comprobante-modal`: `max-width: 380px;`
  - `.modal-botones`: `display: flex; justify-content: flex-end; gap: 0.75rem; margin-top: 1.5rem; padding-top: 1rem; border-top: 1px solid var(--color-borde-suave);`
- **Resultado inmediato:** `Abrir Turno`, `Cerrar Turno`, `Comprobante`, `Anular ítem/comanda`, `Nuevo/Editar Producto`, `Ajustar Stock`, `Registrar Compra`, `Registrar Merma`, `Nuevo/Editar Proveedor`, `Nueva/Editar Categoría`, `Nuevo/Editar Empleado` y todos los modales de `Mesas` pasarán a flotar centrados con fondo difuminado.

### 1.2 Convertir el Banner en Toast Flotante Inteligente
- **Archivos:**
  - `App/frontend/src/app/services/notificacion.service.ts`
  - `App/frontend/src/app/app.html`
  - `App/frontend/src/styles.css`
- **Cambios (sin romper la firma `mostrar(texto: string)`):**
  1. En `NotificacionService`:
     - Mantener `readonly mensaje = signal<string | null>(null)` y `mostrar(texto: string)` 100% compatibles con todas las llamadas existentes.
     - Agregar `readonly tipo = computed<'exito' | 'error' | 'aviso'>(...)` inferido automáticamente del texto (o parámetro opcional `tipo?: 'exito' | 'error' | 'aviso'`):
       - Si empieza/contiene `✓`, `🚀`, `con éxito`, `abierta`, `cerrado`, `actualizad`, `registrad`, `cread`, `habilitado`, `reactivado`, `entregado`, `cobrada` → `'exito'` (verde).
       - Si contiene `Error`, `No se pudo`, `No tienes`, `insuficiente`, `bloqueado`, `Sin conexión`, `incorrect`, `obligatori`, `inválid`, `requiere`, `agotado` → `'error'` (rojo).
       - Caso contrario → `'aviso'` (ámbar/azul).
     - Agregar auto-ocultamiento suave con `setTimeout` de **4500 ms** (reiniciando el timer si llega un nuevo mensaje, sin afectar `limpiar()`).
  2. En `styles.css`, reemplazar `.banner` por un contenedor `.toast-flotante` (`position: fixed; top: 4.5rem; right: 1.25rem; z-index: 1100; max-width: 420px; min-width: 280px; border-radius: var(--radio-md); box-shadow: var(--sombra-lg);`), con variantes `.toast-exito` (verde esmeralda), `.toast-error` (rojo carmesí) y `.toast-aviso` (ámbar/azul), icono visual según tipo y botón `×` discreto.
  3. En `app.html`, aplicar `[class]="'toast-flotante toast-' + notif.tipo()"` y mantener `@if (notif.mensaje(); as m)` con botón `notif.limpiar()`.

### 1.3 Contraste del Navbar y Ocultar Chrome en `/login`
- **Archivos:**
  - `App/frontend/src/app/app.ts`
  - `App/frontend/src/app/app.html`
  - `App/frontend/src/styles.css`
- **Cambios:**
  1. En `app.ts`, inyectar/usar `router.url` o `NavigationEnd` en un signal `esLogin` (o verificar `auth.logueado()`) para ocultar `<nav class="barra">` y quitar el marco `<main>` cuando el usuario está en `/login` (`!auth.logueado()` en login → pantalla limpia completa).
  2. En `styles.css`:
     - Dar a `.barra a` color `#e2e8f0` (y `#ffffff` con fondo `rgba(255, 255, 255, 0.16)` en hover y `background: #ffffff; color: #1e3a8a;` en `.activo` tipo pill nítido!) para que el contraste de `Panel`, `Mesas`, `Pedidos`, `Barra`, `Caja`, `Inventario` y `Personal` sea 100% legible al primer vistazo.
     - En `.barra`, usar `padding: 0.6rem 1.5rem; gap: 1rem;` y en pantallas medianas (`<= 1200px`) compactar padding de links para evitar saltos de línea feos.

- **Gate Fase 1:** `npm --prefix App/frontend run build` y `npm --prefix App/frontend test -- --watch=false` 100% en verde.

---

## Fase 2 — Rediseño del Login: Pantalla Completa Bar/Lounge sin Scroll

> **Objetivo:** Transformar el Login en una bienvenida profesional de POS moderno que quepa cómoda en una sola pantalla (1366×768 y móvil) sin barras ni cajas dobles.

- **Archivos:**
  - `App/frontend/src/app/pages/login/login.html`
  - `App/frontend/src/app/pages/login/login.css`
- **Cambios:**
  1. **Fondo fullscreen elegante:** `.login-contenedor` con `min-height: 100vh; width: 100%; background: radial-gradient(circle at top right, #1e40af 0%, #0f172a 55%, #020617 100%);` (contraste elegante con tarjeta limpia centrada, sin `<nav>` ni `<main>` blanco detrás).
  2. **Tarjeta compacta sin scroll:**
     - `max-width: 420px; padding: 1.75rem 2rem; border-radius: 18px; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);`
     - Cabecera compacta (logo `🍸 JB` + `JaranaBar POS` en una línea horizontal o bloque ajustado).
  3. **Teclado PIN táctil estilizado:**
     - Botones `.btn-num` de `height: 54px` (en vez de `60px` para evitar scroll vertical en laptops), bordes suaves, efecto táctil al presionar (`scale(0.95)`), botón `C` y `⌫` claramente diferenciados.
     - Puntos de PIN con animación suave al llenarse.
  4. **Credenciales Demo en grid 2×2 compacto:**
     - En lugar de 4 filas largas apiladas, mostrar `.ayuda-chips` en `display: grid; grid-template-columns: 1fr 1fr; gap: 0.45rem;` con tipografía compacta (`0.72rem`) y opción visual limpia, para que todo el Login entre perfecto sin barra de desplazamiento.

- **Gate Fase 2:** `npm --prefix App/frontend run build` sin errores.

---

## Fase 3 — Rediseño Operativo: `Pedidos`, `Mesas` y `Barra KDS`

> **Objetivo:** Hacer que las 3 pantallas de operación en salón y barra sean rápidas, alineadas, cómodas al tacto y claras en tablet/desktop.

### 3.1 `Pedidos` (`comandas.html`, `comandas.css`)
1. **Barra superior ordenada en Grid limpio:**
   - Reemplazar la fila desalineada por un grid de 3 zonas bien proporcionadas (`grid-template-columns: minmax(220px, 1.4fr) auto minmax(200px, 1fr); align-items: end; gap: 0.85rem;`):
     - Selector de Mesa (o input `Referencia del cliente` cuando está en modo sin mesa).
     - Toggle compacto de modo (`⚡ Sin Mesa` / `🪑 Con Mesa`) estilizado como switch/pill a la misma altura del select.
     - Buscador de trago/plato con icono `🔍`.
2. **Tarjetas de productos con mejor lectura y menos ruido:**
   - Quitar la repetición visual pesada: mostrar nombre, badge sutil de categoría, precio grande destacado (`1.15rem`, azul/oscuro), pill discreto de stock (`Stock: 45` verde / ámbar si bajo), y botón `+ Añadir` más compacto y elegante (o toque directo en toda la tarjeta con indicador `+`).
3. **Columna derecha (`Comanda Actual`) `sticky`:**
   - `.ticket-columna { position: sticky; top: 4.75rem; }` con `max-height: calc(100vh - 6rem); display: flex; flex-direction: column;` y scroll interno solo en `.ticket-items` para que el botón **`🚀 Enviar a Barra / Cocina`** siempre esté visible.
   - Limpiar los `style="..."` inline de `.alerta-comanda-previa` y moverlos a `comandas.css`.

### 3.2 `Mesas` (`mesas.html`, `mesas.css`)
1. **Tarjetas de salón uniformes y claras:**
   - Altura consistente (`display: flex; flex-direction: column; justify-content: space-between;`), cabecera limpia con zona/icono, badge de estado (`LIBRE`, `OCUPADA`, `CUENTA`), resumen de consumo (`S/ XX.XX · N ítems`) y badge llamativo `🍸 N listo(s)` bien alineado.
   - Botones ordenados en la base de la tarjeta sin saltos irregulares.
2. **Modal de Detalle de Mesa:**
   - Tabla/lista de ítems limpia con estados coloreados (`PENDIENTE`, `EN_PREPARACION`, `LISTO`, `ENTREGADO`), cabecera resumida con total grande y barra inferior de acciones agrupadas por importancia (primarias vs secundarias).

### 3.3 `Barra KDS` (`barra.html`, `barra.css`)
1. **Limpiar `style="..."` inline** del panel `Disponibilidad de la carta` y moverlo a `barra.css`.
2. **Look profesional de pantalla KDS (alto contraste):**
   - Mejorar cabecera de cada ticket KDS: origen destacado (`Mesa 01` o `⚡ Mostrador · Ana`), badge verde **`✓ PAGADO`** si aplica, chip de estación (`🍸 BARRA` / `🍔 COCINA`) y contador de minutos bien visible.
   - Botones de acción táctiles grandes al pie (`▶ Iniciar Preparación`, `✓ Marcar Listo`, `✓ Despachar / Entregar`) con colores claros (ámbar, verde, azul/teal).

- **Gate Fase 3:** `npm --prefix App/frontend run build` y `npm --prefix App/frontend test -- --watch=false` 100% en verde.

---

## Fase 4 — Rediseño de `Caja`, `Inventario`, `Personal` y `Panel`

> **Objetivo:** Dejar el POS de Caja, Inventario, Usuarios y Dashboard alineados, sin `style="..."` inline y con tablas/formularios limpios.

### 4.1 `Caja` (`caja.html`, `caja.css`)
1. **Jerarquía clara entre Apertura, Balance, Tabs POS e Historial:**
   - Selector superior de modo (`🪑 Cobrar Mesa / Comanda` vs `⚡ Venta Directa en Mostrador`) estilizado como segmented control moderno.
   - En `MOSTRADOR`: grid equilibrado (catálogo izquierdo + carrito/pasarela derecha), controles táctiles limpios y botón de cobro destacado.
   - En `Pago Dividido (MIXTO)`: reemplazar el `<div style="display: flex; gap: 8px;">` inline por clase `.mixto-digital-row` en `caja.css`, con espaciado uniforme entre `label` e `input`.
   - Tablas de `Últimas Ventas Emitidas` e `Historial de Turnos` dentro de tarjetas limpias con scroll horizontal seguro en pantallas pequeñas (`.tabla-scroll`).

### 4.2 `Inventario` y `Personal` (`inventario.html/.css`, `usuarios.html/.css`)
1. **Eliminar todos los `style="..."` inline** de `inventario.html` y `usuarios.html`, reemplazándolos por clases CSS limpias (`.acciones-celda`, `.form-grid-2`, `.fila-compra-item`, `.buscador-compacto`).
2. **Tablas responsive:** Envolver tablas anchas en `.tabla-scroll { overflow-x: auto; }` para que nunca rompan el ancho de `<main>`.
3. **Botones de acción en fila (`Editar`, `Ajustar Stock`, `Agotar/Activar`, `Eliminar`):** Tamaño uniforme `.btn-xs` y separación limpia (`gap: 0.4rem`).

### 4.3 `Panel (/dashboard)` y `404` (`dashboard.html/.css`, `no-encontrado.html`)
1. Verificar que los KPIs y gráficos del Admin en `Dashboard` mantengan alineación perfecta en `1280px` y `768px`.
2. Mover estilos inline de `no-encontrado.html` a `no-encontrado.css`.

- **Gate Fase 4:** `npm --prefix App/frontend run build` y `npm --prefix App/frontend test -- --watch=false` 100% en verde.

---

## Fase 5 — Compilación, Despliegue en Docker y Verificación Visual Completa

> **Objetivo:** Reconstruir la imagen del frontend con los nuevos estilos y verificar en vivo que nada se rompió.

1. Ejecutar suite frontend completa:
   ```powershell
   npm --prefix App/frontend test -- --watch=false
   npm --prefix App/frontend run build
   ```
2. Reconstruir solo el frontend (o compose completo) sin tocar el volumen de BD:
   ```powershell
   docker compose -f App/docker-compose.yml --env-file App/.env up -d --build frontend
   ```
3. **Checklist de verificación visual en `http://localhost:8081`:**
   - `/login`: sin barra superior, sin scroll vertical, tarjeta centrada sobre fondo elegante.
   - `/caja`: al pulsar `Abrir Turno de Caja`, `Cerrar Turno`, o emitir comprobante, el modal **flota centrado con fondo oscuro difuminado** (nunca al final de la página).
   - Toast de notificación: aparece flotando arriba a la derecha en verde (éxito) o rojo (error), sin empujar la pantalla, y se cierra solo.
   - Navbar: todos los íconos y textos de enlaces se leen nítidos sobre la barra azul.
   - `/comandas`: barra superior alineada, ticket derecho `sticky`, botón de enviar siempre accesible.
   - `/mesas`, `/barra`, `/inventario`, `/usuarios`: cero estilos rotos, cero desbordamientos horizontales, todos los botones e interacciones funcionando igual que antes.
