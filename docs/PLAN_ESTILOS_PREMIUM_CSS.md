# Plan Maestro de Estilo Visual Orgánico y Amigable — JaranaBar POS (100% PURO CSS)

> **REGLA ESTRICTA E INQUEBRANTABLE:**
> Este trabajo es **EXCLUSIVAMENTE en archivos `.css`** (`App/frontend/src/styles.css` y los 8 archivos `.css` de páginas en `App/frontend/src/app/pages/**`).
> - **PROHIBIDO modificar** cualquier archivo `.html`, `.ts`, `.spec.ts`, `.json` o backend `.java`.
> - **CERO cambios de estructura DOM:** trabajar únicamente estilizando las clases y elementos que ya existen hoy en las plantillas.
> - **CERO advertencias de presupuesto Angular (`anyComponentStyle: 12kB`):** en lugar de pegar bloques nuevos al final de cada `.css`, **limpiar, fusionar reglas duplicadas y reemplazar colores viejos** para que ningún `.css` de componente supere **11.5 kB** (`caja.css` hoy ronda ~11.5 kB; consolidarlo).

---

## Dirección de Arte: "Warm Gastro-Editorial" (Antigravity + Airbnb/Instagram + Toast POS)

¿Por qué la app todavía parecía "plantilla de IA" pese a estar ordenada?
1. Usaba el **azul eléctrico corporativo genérico (`#1d4ed8` / `#1e3a8a`)** y grises fríos hospitalarios (`#f1f5f9` / `#cbd5e1`).
2. Encerraba toda la página dentro de una caja blanca `<main>` con borde, metiendo tarjetas blancas dentro de otra caja blanca.
3. Usaba la fuente por defecto de Windows (`Segoe UI`) sin `tabular-nums` para precios/montos.
4. Dejaba los emojis sueltos en crudo en vez de envolverlos en **cápsulas suaves pastel (*squircles*)** amigables al ojo.
5. Usaba bordes gruesos (`2px`, `border-top: 6px`) en vez de sombras ambientales multicapa, cristal esmerilado (*frosted glass*) y formas orgánicas tipo cápsula (*pill*).

### La Nueva Identidad Visual (Cálida, Clara, Moderna y Humana)
- **Lienzo cálido amigable al ojo:** Blanco hueso / alabastro suave (`#FAF8F5`) sin marco blanco en `<main>`, dejando que las tarjetas blanco puro (`#FFFFFF`) floten con aire como en **Airbnb, Uber Eats y Antigravity**.
- **Barra superior de Cristal Cálido (*Instagram / Airbnb Light Glass*):** Adiós a la barra azul pesada. Navbar blanca translúcida (`rgba(255, 255, 255, 0.86)` + `backdrop-filter: blur(16px) saturate(180%)`), isotipo `JB` en degradado artesanal **Coral-Ámbar (`#EA580C → #E11D48`)**, enlaces suaves y pestaña activa en **cápsula Carbón Antigravity (`#18181B`, texto blanco)**.
- **Acento Gastronómico con Personalidad (*Toast POS / KFC / Restaurantes modernos*):**
  - Acción ejecutiva / navegación activa: **Carbón Profundo (`#18181B`)**.
  - Acción gastronómica / precios / CTA clave: **Terracota Coral Cálido (`#E0482D`, hover `#C5371E`, suave `#FFF2EF`)** — vivo, apetitoso y cero cansado.
  - Estados suaves y armónicos: **Verde Salvia Esmeralda (`#0D9488` / `#059669`, fondo `#ECFDF5`)**, **Miel Ámbar (`#D97706`, fondo `#FFFBEB`)** y **Rosa Carmesí Suave (`#E11D48`, fondo `#FFF1F2`)**.
- **Tipografía de Producto Real:** `Plus Jakarta Sans` (redondeada, cálida, ultra legible) + `JetBrains Mono` / `tabular-nums` para montos `S/`, reloj y comprobantes + pila de emojis amigables (`'Apple Color Emoji', 'Noto Color Emoji', 'Segoe UI Emoji'`) envueltos en mini-cápsulas suaves.

---

## Fase 1 — Sistema de Diseño Maestro, Tipografía, Navbar Cristal e Íconos Amigables (`styles.css`)

**Archivo único:** `App/frontend/src/styles.css`

### 1.1 Tipografía Web Ligera (sin romper budgets)
- En la primera línea de `styles.css`, importar únicamente `Plus Jakarta Sans` y `JetBrains Mono` *(NO importar `Noto Color Emoji` por red porque pesa >20 MB; declararlo solo en la pila local de `font-family`)*:
  ```css
  @import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&family=JetBrains+Mono:wght@500;700&display=swap');
  ```
- Definir variables tipográficas en `:root`:
  ```css
  --font-sans: 'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif, 'Apple Color Emoji', 'Noto Color Emoji', 'Segoe UI Emoji';
  --font-mono: 'JetBrains Mono', ui-monospace, 'Cascadia Code', Consolas, monospace;
  ```
- Aplicar `font-variant-numeric: tabular-nums;` globalmente en tablas (`td`), precios, totales, KPIs y reloj para que todos los números alineen como en un POS bancario/comercial real.

### 1.2 Nueva Paleta de Variables `:root` (Cero Azul Genérico `#1d4ed8`)
Reemplazar los tokens en `:root` manteniendo **exactamente los mismos nombres de variables** (para no romper ningún componente) y sumando tokens de diseño fino:
```css
:root {
  /* Marca y Acentos (Editorial Carbón + Coral Gastronómico) */
  --color-ink: #18181b;              /* Carbón Antigravity para pills activas y títulos */
  --color-ink-hover: #27272a;
  --color-primario: #e0482d;         /* Coral Terracota Gastronómico (cálido y vivo) */
  --color-primario-hover: #c5371e;
  --color-primario-suave: #fff2ef;
  --color-primario-borde: #ffd5cc;

  /* Semáforo Operativo Armónico (Pastel + Tinta rica) */
  --color-exito: #059669;
  --color-exito-hover: #047857;
  --color-exito-suave: #ecfdf5;

  --color-aviso: #d97706;
  --color-aviso-hover: #b45309;
  --color-aviso-suave: #fffbeb;

  --color-peligro: #e11d48;          /* Carmesí moderno (menos chillón que #dc2626) */
  --color-peligro-hover: #be123c;
  --color-peligro-suave: #fff1f2;

  /* Lienzo Cálido y Superficies */
  --bg-app: #faf8f5;                 /* Alabastro / Blanco hueso amigable al ojo */
  --bg-superficie: #ffffff;          /* Tarjetas flotantes puras */
  --bg-destacado: #f4f2ee;           /* Piedra cálida muy sutil para inputs/fondos internos */
  --color-borde: #e4e0d8;            /* Borde cálido fino */
  --color-borde-suave: #efece6;      /* Línea divisoria casi invisible */

  /* Textos */
  --texto-principal: #18181b;
  --texto-secundario: #57534e;       /* Gris piedra cálido (Stone 600) */
  --texto-atenuado: #a8a29e;
  --texto-blanco: #ffffff;

  /* Formas Orgánicas y Sombras Difusas Estilo Apple / Antigravity */
  --radio-sm: 10px;
  --radio-md: 16px;
  --radio-lg: 22px;
  --radio-full: 9999px;
  --sombra-sm: 0 1px 2px rgba(24, 24, 27, 0.04), 0 4px 12px -2px rgba(24, 24, 27, 0.03);
  --sombra-md: 0 4px 12px -2px rgba(24, 24, 27, 0.06), 0 12px 28px -6px rgba(24, 24, 27, 0.05);
  --sombra-lg: 0 18px 40px -10px rgba(24, 24, 27, 0.12), 0 4px 12px -2px rgba(24, 24, 27, 0.05);
  --ease-out-expo: cubic-bezier(0.22, 1, 0.36, 1);
}
```

### 1.3 Liberar `<main>` (Adiós a la caja dentro de caja)
- En `main`: quitar fondo blanco, borde y sombra (`background: transparent; border: none; box-shadow: none; max-width: 1440px; margin: 0 auto; padding: 1.5rem 2rem 2.5rem;`).
- Dejar que el fondo cálido `--bg-app` (`#FAF8F5`) rodee directamente las tarjetas blancas de cada pantalla.
- Estilizar `h2` con `letter-spacing: -0.025em; font-weight: 800; border-bottom: none;` para un look editorial limpio (sin subrayados grises anticuados).

### 1.4 Navbar Cristal Cálido (*Frosted Glass*) + Cápsulas de Emojis Amigables
- `.barra`:
  - `background: rgba(255, 255, 255, 0.86); backdrop-filter: blur(16px) saturate(180%); -webkit-backdrop-filter: blur(16px) saturate(180%);`
  - `border-bottom: 1px solid rgba(24, 24, 27, 0.07); box-shadow: 0 4px 20px -8px rgba(24, 24, 27, 0.06); color: var(--texto-principal);`
- `.logo-badge`:
  - Convertir el `🍸 JB` en un **isotipo vibrante**: `background: linear-gradient(135deg, #ea580c 0%, #e11d48 100%); color: #ffffff; border-radius: 12px; padding: 0.4rem 0.7rem; border: none; box-shadow: 0 6px 16px -4px rgba(225, 29, 72, 0.4);`
- `.logo-texto strong`: `color: var(--texto-principal); letter-spacing: -0.03em;`
- `.logo-sub`: `color: var(--color-primario); font-weight: 700; letter-spacing: 0.1em;`
- `.barra a` (enlaces del menú):
  - `color: var(--texto-secundario); border-radius: var(--radio-full); padding: 0.42rem 0.9rem; font-weight: 600;`
  - `.nav-icon`: envolver cada emoji en una mini-burbuja sutil (`display: inline-flex; align-items: center; justify-content: center; width: 24px; height: 24px; border-radius: 8px; background: rgba(24, 24, 27, 0.045); font-size: 0.92rem; transition: transform 0.2s var(--ease-out-expo), background 0.2s;`).
  - `.barra a:hover`: `color: var(--texto-principal); background: var(--bg-destacado); transform: none;` y `.barra a:hover .nav-icon { transform: scale(1.1); }`.
  - `.barra a.activo`: **Cápsula Carbón Antigravity** (`background: var(--color-ink); color: #ffffff; box-shadow: 0 4px 12px rgba(24, 24, 27, 0.18);`) con `.barra a.activo .nav-icon { background: rgba(255, 255, 255, 0.16); }`.
- `.reloj-chip`: cápsula clara elegante (`background: var(--bg-destacado); color: var(--texto-secundario); border: 1px solid var(--color-borde-suave); font-family: var(--font-mono); font-variant-numeric: tabular-nums;`).
- `.barra .usuario-chip`: cápsula perla (`background: var(--bg-destacado); border: 1px solid var(--color-borde-suave);`), `.usuario-avatar` dentro de circulito blanco con sombra suave (`width: 30px; height: 30px; border-radius: 50%; background: #ffffff; display: inline-flex; align-items: center; justify-content: center; box-shadow: var(--sombra-sm);`), `.usuario-nombre` en `var(--texto-principal)`, `.usuario-rol-tag` en `var(--texto-secundario)`.
- `.btn-salir`: pastilla rosa suave amigable (`background: #ffe4e6 !important; color: #be123c !important; font-weight: 700 !important;`) que al hacer hover pasa a `#e11d48 !important; color: #ffffff !important;`.

### 1.5 Botones, Inputs, Tablas, Badges, Modales y Toasts Orgánicos
- **Botones (`button, .btn`):**
  - Bordes redondeados cómodos (`border-radius: 12px;` o pill en selectores), transición elástica `0.2s var(--ease-out-expo)`, sombra cálida sutil, efecto táctil `active { transform: scale(0.98); }`.
  - `.btn-secundario`: fondo `#ffffff`, borde `1px solid var(--color-borde)`, texto `var(--texto-principal)`, hover `--bg-destacado`.
- **Inputs y Selects (`input, select, textarea`):**
  - `border-radius: 12px; border: 1px solid var(--color-borde); background: #ffffff; padding: 0.65rem 0.9rem;`
  - `:focus`: `border-color: var(--color-primario); box-shadow: 0 0 0 4px rgba(224, 72, 45, 0.12);` (reemplazar el halo azul viejo `rgba(37,99,235,0.15)`).
- **Tablas tipo Revista Moderna (`table`, `th`, `td`):**
  - Sin cebreado pesado: quitar `tbody tr:nth-child(even)` gris frío; usar fondo blanco limpio, `th` con letra pequeña espaciada (`0.73rem`, `--texto-secundario`, fondo `#faf9f7`, borde inferior `1px solid var(--color-borde)`), filas con transición suave y hover cálido `#fffaf8`.
- **Badges suaves sin bordes duros:**
  - En `.badge-libre`, `.badge-ocupada`, `.badge-cuenta`: quitar el borde sólido chillón o hacerlo `1px solid` muy translúcido (`rgba(...)`), con relleno pastel suave y `font-weight: 700; letter-spacing: 0.03em;`.
- **Toasts y Modales:**
  - `.toast-flotante`: tarjeta blanca con cristal sutil (`background: rgba(255, 255, 255, 0.95); backdrop-filter: blur(12px); border-radius: 16px; border: 1px solid var(--color-borde-suave); box-shadow: var(--sombra-lg);`), donde `.toast-icono` va dentro de un circulito de color pastel verde/rojo/ámbar en vez de teñir todo el fondo del cartel. ¡Mucho más limpio estilo Apple/Linear!
  - `.modal-overlay`: `background: rgba(24, 24, 27, 0.42); backdrop-filter: blur(6px);`
  - `.modal-contenido`: `border-radius: 22px; border: 1px solid rgba(255,255,255,0.7); box-shadow: 0 24px 60px -12px rgba(24, 24, 27, 0.25);`

- **Gate Fase 1:** `npm --prefix App/frontend run build` (0 errores, 0 warnings).

---

## Fase 2 — Login Cálido Nocturno-Editorial y Panel Ejecutivo (`login.css`, `dashboard.css`, `no-encontrado.css`)

### 2.1 `login.css` — Bienvenida tipo Lounge / Gastro Boutique (sin azul frío)
- Reemplazar el fondo azul marino frío por una atmósfera cálida y sofisticada (o crema editorial con halos cálidos suaves, ¡amigable al ojo como pidió el usuario!):
  - **Fondo claro cálido tipo Antigravity / Instagram:**
    `background: radial-gradient(circle at 15% 15%, rgba(251, 146, 60, 0.16) 0%, transparent 45%), radial-gradient(circle at 85% 80%, rgba(225, 29, 72, 0.12) 0%, transparent 50%), #faf8f5;`
  - `.login-tarjeta`: tarjeta blanca pura flotante (`border-radius: 24px; border: 1px solid var(--color-borde-suave); box-shadow: 0 24px 54px -14px rgba(24, 24, 27, 0.10), 0 4px 16px -4px rgba(24, 24, 27, 0.04);`).
  - `.login-logo`: degradado cálido `linear-gradient(135deg, #ea580c 0%, #e11d48 100%)` con sombra coral suave (`rgba(225, 29, 72, 0.28)`).
  - `.login-tabs`: cápsula redondeada (`border-radius: 14px; background: var(--bg-destacado);`), `.tab-btn.activo` blanco con texto `var(--texto-principal)`.
  - `.pin-punto`: borde suave piedra, `.pin-punto.lleno` en coral cálido (`var(--color-primario)`) con brillo suave `rgba(224, 72, 45, 0.35)`.
  - `.btn-num`: teclas redondeadas (`border-radius: 16px; background: #ffffff; border: 1px solid var(--color-borde-suave); box-shadow: 0 2px 6px rgba(24, 24, 27, 0.04); font-family: var(--font-sans);`), hover cálido `--color-primario-suave`, manteniendo `height: 54px` para que **siga cabiendo en 1366×768 sin scroll**.
  - `.chip`: pastillas suaves en `--bg-destacado` sin bordes duros.

### 2.2 `dashboard.css` y `no-encontrado.css` — Panel Ejecutivo Limpio y Cálido
- `.dashboard-hero`: reemplazar el rectángulo celeste `#eff6ff / #dbeafe / #bfdbfe` por una tarjeta editorial cálida (`background: linear-gradient(135deg, #ffffff 0%, #fff7f4 100%); border: 1px solid var(--color-borde-suave); border-radius: var(--radio-lg); box-shadow: var(--sombra-sm);`), título en `var(--texto-principal)` (`letter-spacing: -0.025em`).
- `.tarjeta-kpi`: quitar esos bordes gruesos viejos `border-top: 5px solid ...` (típicos de plantillas antiguas) y en su lugar dar tarjetas limpias `border-radius: var(--radio-lg); border: 1px solid var(--color-borde-suave);` donde el **color semántico vive en la cápsula del ícono `.kpi-icono`** (`width: 44px; height: 44px; border-radius: 14px; display: inline-flex; align-items: center; justify-content: center;`):
  - `.kpi-ventas .kpi-icono`: fondo `#ecfdf5`
  - `.kpi-ocupacion .kpi-icono`: fondo `#fff2ef`
  - `.kpi-kds .kpi-icono`: fondo `#fffbeb`
  - `.kpi-stock .kpi-icono`: fondo `#fff1f2`
- `.trago-barra-progreso`: reemplazar el azul `#3b82f6 → #1d4ed8` por degradado cálido `linear-gradient(90deg, #fb923c 0%, #e0482d 100%)`.
- `.btn-panel-link`: reemplazar `#bfdbfe` por pastilla suave `--bg-destacado` / hover `--color-ink` blanco.
- `.btn-acceso`: tarjetas suaves con `.acceso-icon` dentro de un squircle cálido de `42px` (`background: var(--bg-destacado); border-radius: 12px;`).
- `no-encontrado.css`: darle a `.no-encontrado` una tarjeta blanca centrada (`max-width: 460px; margin: 3rem auto; background: var(--bg-superficie); border-radius: var(--radio-lg); box-shadow: var(--sombra-md); border: 1px solid var(--color-borde-suave);`) con `.no-encontrado-icono` en squircle suave.

- **Gate Fase 2:** `npm --prefix App/frontend run build` (0 errores, 0 warnings).

---

## Fase 3 — Salón, Comandera Gastronómica y Pantalla KDS (`mesas.css`, `comandas.css`, `barra.css`)

### 3.1 `mesas.css` — Salón Orgánico y Amigable
- Consolidar reglas duplicadas del archivo para mantenerlo ligero (<10 kB).
- `.filtros-barra`: convertirlo en una barra de pastillas flotante blanca (`background: #ffffff; border-radius: var(--radio-full); padding: 0.4rem 0.6rem; box-shadow: var(--sombra-sm); width: fit-content; max-width: 100%;`), donde `.filtro-btn` es `border-radius: var(--radio-full)` y `.filtro-btn.activo` usa cápsula carbón (`background: var(--color-ink); color: #ffffff;`).
- `.tarjeta-mesa`:
  - Quitar el borde superior tosco de `6px` y usar tarjetas redondeadas suaves (`border-radius: var(--radio-lg); border: 1px solid var(--color-borde-suave); box-shadow: var(--sombra-sm);`) con un indicador lateral o tinte sutil superior:
    - `.estado-libre`: borde suave `#d1fae5` y `.mesa-icono-zona` con fondo menta `#ecfdf5`.
    - `.estado-ocupada`: borde suave `#ffe4e6` y `.mesa-icono-zona` con fondo blush `#fff1f2`.
    - `.estado-pidiendo_cuenta`: borde suave `#fde68a` y `.mesa-icono-zona` con fondo miel `#fffbeb`.
  - `.mesa-icono-zona`: squircle amigable de `46px × 46px` (`display: inline-flex; align-items: center; justify-content: center; border-radius: 14px; border: none; font-size: 1.45rem;`).
  - `.mesa-total` y `.detalle-total-monto`: `font-variant-numeric: tabular-nums; letter-spacing: -0.02em;`.

### 3.2 `comandas.css` — Catálogo Estilo Uber Eats / Rappi / KFC + Ticket de Recibo Limpio
- **CRÍTICO DE LAYOUT:** Preservar intactos `minmax(0, 1fr)`, la altura `46px` de controles en `.mesa-selector-barra` y `position: sticky; top: 4.75rem;` de `.ticket-columna`.
- `.mesa-selector-barra`: tarjeta blanca limpia (`background: #ffffff; border: 1px solid var(--color-borde-suave); border-radius: var(--radio-lg); box-shadow: var(--sombra-sm); padding: 1rem 1.15rem;`).
- `.chip-cat`: pastillas suaves sin borde pesado (`border: 1px solid var(--color-borde-suave); background: #ffffff;`); `.chip-cat.activo` en cápsula Carbón (`background: var(--color-ink); color: #ffffff; border-color: var(--color-ink); box-shadow: 0 4px 12px rgba(24, 24, 27, 0.15);`) — ya no ese azul chillón.
- `.tarjeta-producto`:
  - Estilo menú gastronómico moderno: `border-radius: 18px; border: 1px solid var(--color-borde-suave); padding: 1.05rem; background: #ffffff; box-shadow: var(--sombra-sm); transition: transform 0.2s var(--ease-out-expo), box-shadow 0.2s, border-color 0.2s;`
  - Hover suave: `border-color: var(--color-primario-borde); box-shadow: var(--sombra-md); transform: translateY(-3px);`
  - `.prod-precio`: color tinta carbón profundo (`var(--texto-principal)`) o coral cálido con `font-size: 1.2rem; font-weight: 800; font-variant-numeric: tabular-nums;`.
  - `.btn-agregar`: pastilla redondeada cálida (`border-radius: var(--radio-full); background: var(--color-primario-suave); color: var(--color-primario); border: 1px solid transparent; font-weight: 700; padding: 0.42rem 0.75rem;`) que en hover pasa a coral sólido `#e0482d` con texto blanco (eliminar el `#bfdbfe` azul viejo).
- `.ticket-tarjeta` (Comanda Actual):
  - `border-radius: 20px; border: 1px solid var(--color-borde-suave); box-shadow: var(--sombra-md);`
  - Controles `.cantidad-controles`: cápsula redondeada (`border-radius: var(--radio-full); background: var(--bg-destacado); border: 1px solid var(--color-borde-suave); padding: 2px;`) con botones `.btn-qty` circulares blancos (`border-radius: 50%; background: #ffffff; color: var(--texto-principal);`) — ¡se ve súper moderno estilo app de delivery!

### 3.3 `barra.css` — KDS Moderno, Limpio y Amigable
- Consolidar reglas duplicadas de `.ticket-header`, `.pill-pagado` y `.btn-despachar`.
- `.selector-estacion` y `.filtros-kds`: pastillas redondeadas limpias con `.activo` en `var(--color-ink)` blanco.
- `.ticket-kds`:
  - `border-radius: 18px; border: 1px solid var(--color-borde-suave); box-shadow: var(--sombra-md);`
  - `.ticket-header`: carbón cálido suave `#1c1917` (Stone 900, más amigable que el azul noche `#0f172a`), con `.ticket-espera` en cápsula clara `tabular-nums`.
  - Indicador de estado fino y elegante (`border-top: 4px solid ...`), `.ticket-notas` tipo post-it crema suave (`background: #fffbeb; border-left: 3px solid #f59e0b; border-radius: 10px;`).
  - `.icono-libre`: dentro de un círculo menta/crema de `72px` centrado.
  - Botones KDS redondeados (`border-radius: 12px`) con colores bien diferenciados: Iniciar (ámbar cálido), Listo (esmeralda), Despachar (teal `#0d9488`).

- **Gate Fase 3:** `npm --prefix App/frontend run build` (0 errores, 0 warnings).

---

## Fase 4 — Punto de Venta en Caja, Inventario y Personal (`caja.css`, `inventario.css`, `usuarios.css`)

### 4.1 `caja.css` — POS Comercial Limpio (Consolidar para bajar de 11.5 kB)
- **Importante:** Unificar las reglas repetidas del final del archivo (`.pos-layout`, `.historial-ventas-seccion`, `.btn-cobrar-accion`) para reducir tamaño de archivo y evitar el warning de 12 kB.
- `.tarjeta-balance`: `border-radius: var(--radio-lg); border: 1px solid var(--color-borde-suave); box-shadow: var(--sombra-sm);` con `.balance-monto` en `tabular-nums` (`letter-spacing: -0.02em`).
- `.caja-bloqueada-banner`: tarjeta limpia y acogedora (`background: #ffffff; border: 1px solid var(--color-borde-suave); border-radius: var(--radio-lg); box-shadow: var(--sombra-sm);`) con `.icono-bloqueo` dentro de un squircle cálido de `68px` (`background: var(--color-aviso-suave); border-radius: 20px; display: inline-flex; align-items: center; justify-content: center;`).
- `.selector-modo-pos`: cápsula blanca con `.modo-pos-btn.activo` en `var(--color-ink)` (`#18181b`) texto blanco.
- `.panel-precuenta` y `.panel-pasarela`: `border-radius: var(--radio-lg); border: 1px solid var(--color-borde-suave); box-shadow: var(--sombra-sm);`.
- `.btn-tipo` y `.btn-metodo`: tarjetas-botón redondeadas (`border-radius: 12px; background: var(--bg-destacado); border: 1.5px solid transparent;`); `.activo` con fondo `--color-primario-suave`, borde `--color-primario` y texto `--color-primario`.
- `.btn-denom`: botones táctiles tipo tecla blanca con sombra suave y números tabulares.
- `.prod-mostrador`: mini-tarjetas redondeadas (`border-radius: 12px; background: #ffffff; border: 1px solid var(--color-borde-suave);`) con hover coral suave.

### 4.2 `inventario.css` y `usuarios.css` — Tablas y Pestañas Estilo SaaS Moderno
- `.pestanas-inventario` y `.pestanas-usuarios`: barra segmentada blanca/piedra redondeada (`border-radius: 14px; background: #ffffff; border: 1px solid var(--color-borde-suave); padding: 0.35rem; box-shadow: var(--sombra-sm);`), donde `.tab-btn.activo` usa cápsula `var(--color-ink)` con texto blanco.
- `.seccion-stock, .seccion-compras, .seccion-mermas, .seccion-proveedores` y `.seccion-personal, .seccion-auditoria`: tarjetas blancas limpias (`border-radius: var(--radio-lg); border: 1px solid var(--color-borde-suave); box-shadow: var(--sombra-sm); padding: 1.35rem;`).
- `.alerta-stock-critico`: tarjeta suave blush (`background: #fff1f2; border: 1px solid #fecdd3; border-radius: var(--radio-lg);`) con `.alerta-icono` en squircle blanco de `46px` y `.chip-alerta` tipo pill redondeada (`border-radius: var(--radio-full)`).
- `.badge-admin`, `.badge-bartender`, `.badge-mesero`, `.badge-cajero`: pastillas pastel armonizadas sin bordes oscuros chillones.

- **Gate Fase 4:** `npm --prefix App/frontend test -- --watch=false` y `npm --prefix App/frontend run build` (comprobar **0 errores y 0 warnings de budget**).

---

## Fase 5 — Reconstrucción Docker y Auditoría Visual Final

1. Validar que **únicamente archivos `.css`** hayan sido modificados (cero cambios en `.html`, `.ts` o backend).
2. Ejecutar pruebas y compilación de producción:
   ```powershell
   npm --prefix App/frontend test -- --watch=false
   npm --prefix App/frontend run build
   ```
3. Reconstruir el contenedor `frontend` en Docker:
   ```powershell
   docker compose -f App/docker-compose.yml --env-file App/.env up -d --build frontend
   ```
4. **Inspección visual en `http://localhost:8081` (1366×768 y 768px):**
   - Comprobar que **no quede ningún rastro del azul eléctrico viejo (`#1d4ed8` / `#eff6ff` / `#bfdbfe`)** en navbar, login, hero, botones ni chips.
   - Comprobar que la **navbar cristal cálido** sea 100% legible, en una sola línea a 1280px/1366px, con la pestaña activa en cápsula carbón y el logo `JB` coral-ámbar.
   - Comprobar que `/login` siga midiendo `<= 768px` sin scroll vertical.
   - Comprobar que en `/comandas` la barra superior siga alineada, la columna derecha siga `sticky` y las tarjetas tengan el nuevo look gastronómico.
   - Comprobar que no exista desborde horizontal en ninguna pantalla y que todos los modales y toasts se vean limpios y centrados.
