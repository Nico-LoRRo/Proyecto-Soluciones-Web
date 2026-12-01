# Plan Maestro de Implementación por Fases — Mejoras de Flujo y UX Profesional (JaranaBar ERP)

> **Propósito:** Elevar JaranaBar de un prototipo funcional a un sistema POS & Salón profesional, intuitivo, automatizado y sin fricciones entre roles (**Admin, Mesero, Bartender y Cajero**), integrando **12 mejoras** de extremo a extremo sobre la base actual ya auditada y endurecida.
>
> **Alcance:** Backend Spring Boot 4.1.1 / Java 21 / SQLite (`App/backend`), Frontend Angular 22 (`App/frontend`), OpenAPI (`App/docs/openapi-jaranabar.json`) y entorno Docker local (`App/.env`).

---

## 0. Reglas de Oro e Invariantes (NO romper lo ya corregido)

Antes de editar cualquier archivo, respetar estrictamente estas garantías de seguridad e integridad ya verificadas:

1. **Arqueo ciego intacto:** `CajaController.vistaSegunRol(...)` debe seguir ocultando (`null`) `totalEfectivoSistema`, `totalYapeSistema` y `totalTarjetaSistema` para roles distintos de `ROLE_ADMIN` mientras el turno esté `ABIERTO`. `GET /api/v1/ventas` sigue restringido a `ADMIN` y `CAJERO`.
2. **Seguridad de credenciales y PIN:**
   - `Usuario.password` y `Usuario.pin` nunca se serializan (`@JsonIgnore`); solo se expone `tienePin`.
   - `validarPinAdmin` conserva su rate limiting por usuario solicitante y exigencia de admin activo.
   - Toda anulación de ítem o cancelación de comanda registra su auditoría en la tabla `anulaciones`.
   - Al **crear** usuario la contraseña es obligatoria (mín. 6 caracteres); al **editar** usuario, contraseña o PIN en blanco conservan los valores actuales.
3. **Compatibilidad con SQLite existente (MUY IMPORTANTE):**
   - El proyecto usa SQLite con `spring.jpa.hibernate.ddl-auto=update` sobre un volumen persistente (`jaranabar_sqlite_data`).
   - SQLite rechaza `ALTER TABLE ... ADD COLUMN ... NOT NULL` sin `DEFAULT` sobre tablas ya pobladas.
   - **Regla:** Toda columna nueva agregada a entidades JPA existentes (`Categoria.estacion`, `Pedido.referenciaCliente`) **DEBE** ser `nullable = true` en `@Column` y manejar su valor por defecto en Java (constructor, `@PrePersist` y getter defensivo).
4. **Contrato de Pre-Cuenta:** La pre-cuenta es `POST /api/v1/ventas/mesa/{mesaId}/pre-cuenta` (no `GET`).
5. **Protección de historial:** No se pueden eliminar mesas con pedidos históricos ni proveedores con compras registradas (`409 Conflict`).
6. **Codificación UTF-8:** Todo archivo Java/TS/HTML debe guardarse en UTF-8 limpio, sin caracteres corruptos (``).

---

## Mapa de Trazabilidad (12 Mejoras → Fases)

| # | Mejora | Tipo | Fase |
|---|---|---|---|
| 1 | Estado final `ENTREGADO` ("Despachar / Entregar") en KDS y Mesas | Agregar | Fase 1 + Fase 3 |
| 2 | Aviso visual en `Mesas` cuando hay tragos `LISTO` para recoger | Mejorar | Fase 1 + Fase 3 |
| 3 | Filtro de estación en KDS (`🍸 Barra` vs. `🍔 Cocina`) | Agregar | Fase 1 + Fase 3 |
| 4 | Operar toda la mesa desde un solo clic en `Mesas` (panel de detalle vivo) | Mejorar | Fase 3 |
| 5 | Auto-apertura de mesa al enviar primera comanda (sin paso previo obligatorio) | Simplificar | Fase 3 |
| 6 | "Venta Directa en Mostrador" en 1 paso dentro de `Caja` (`itemsDirectos`) | Agregar | Fase 1 + Fase 4 |
| 7 | Quitar "Venta Rápida" por defecto en `/comandas` + referencia obligatoria si es sin mesa | Simplificar | Fase 1 + Fase 3 |
| 8 | Candados anti-errores antes de Cobrar y antes de Cerrar Turno | Agregar | Fase 1 + Fase 4 |
| 9 | Aterrizaje post-login según rol + eliminar paneles censurados para roles operativos | Mejorar | Fase 2 |
| 10 | Auto-actualización silenciosa en vivo en `Mesas` (8s) y `Caja` (10s) | Mejorar | Fase 3 + Fase 4 |
| 11 | Edición completa en `Inventario`: editar Producto, CRUD Categorías, editar/eliminar Proveedor | Agregar | Fase 5 |
| 12 | Modal completo de edición de Usuario (nombre, rol, clave/PIN opcionales) + actualizar `App/.env` | Mejorar | Fase 5 |

---

## Fase 1 — Backend: Ciclo `ENTREGADO`, Estaciones, Referencia Cliente, Resumen de Mesas y Candado de Cierre

> **Objetivo:** Dejar todos los modelos, repositorios, servicios, endpoints, seguridad y pruebas E2E del backend listos y verdes antes de tocar pantallas complejas del frontend.

### 1.1 Estación de preparación en `Categoria` (Mejora #3)
- **Archivos:**
  - `App/backend/src/main/java/com/percy/cursos/model/Categoria.java`
  - `App/backend/src/main/java/com/percy/cursos/dto/CategoriaDTO.java`
  - `App/backend/src/main/java/com/percy/cursos/service/CategoriaService.java`
  - `App/backend/src/main/java/com/percy/cursos/config/DataInitializer.java`
- **Cambios:**
  1. En `Categoria.java`, agregar campo nullable-safe:
     ```java
     @Column(name = "estacion", length = 20)
     private String estacion = "BARRA"; // BARRA | COCINA
     ```
     En `getEstacion()` devolver `(estacion == null || estacion.isBlank()) ? "BARRA" : estacion;` para compatibilidad inmediata con filas antiguas en SQLite. Agregar constructor sobrecargado `Categoria(String nombre, String descripcion, String estacion)`.
  2. En `CategoriaDTO.java`, agregar campo `private String estacion = "BARRA";` con getters/setters.
  3. En `CategoriaService.java`, crear helper `normalizarEstacion(String estacion)`: si es null/blank devuelve `"BARRA"`; si no es `"BARRA"` ni `"COCINA"` (case-insensitive) lanza `BadRequestException("La estación debe ser BARRA o COCINA")`. Aplicarlo en `crear(...)` y `actualizar(...)`.
  4. En `DataInitializer.java`:
     - Sembrar `"Piqueos y Tapas"` con estación `"COCINA"` y las otras 3 categorías con `"BARRA"`.
     - *(Opcional útil para BD ya poblada)* Si ya existen categorías y `"Piqueos y Tapas"` tiene `estacion == null`, actualizarla a `"COCINA"` (sin sobreescribir cambios manuales si ya tiene valor).

### 1.2 Referencia de cliente para ventas sin mesa (Mejoras #6 y #7)
- **Archivos:**
  - `App/backend/src/main/java/com/percy/cursos/model/Pedido.java`
  - `App/backend/src/main/java/com/percy/cursos/dto/CrearPedidoRequest.java`
  - `App/backend/src/main/java/com/percy/cursos/dto/CobrarVentaRequest.java`
  - `App/backend/src/main/java/com/percy/cursos/service/PedidoService.java`
  - `App/backend/src/main/java/com/percy/cursos/service/VentaService.java`
- **Cambios:**
  1. En `Pedido.java`, agregar campo nullable-safe:
     ```java
     @Column(name = "referencia_cliente", length = 80)
     private String referenciaCliente;
     ```
     Con getter/setter.
  2. En `CrearPedidoRequest.java` y `CobrarVentaRequest.java`, agregar `@Size(max = 80) private String referenciaCliente;` con getter/setter.
  3. En `PedidoService.registrarComanda(...)`: cuando `req.getMesaId() == null`, guardar `pedido.setReferenciaCliente(limpiarTexto(req.getReferenciaCliente()))` (si viene en blanco queda `null`, el frontend exigirá un texto al crear desde `/comandas` y pondrá `"Mostrador"` por defecto desde `Caja`).
  4. En `VentaService.cobrarCuenta(...)` (bloque `else` de `itemsDirectos`): propagar `pedidoReq.setReferenciaCliente(...)` (usar `req.getReferenciaCliente()` si no está vacío, o `"Mostrador"` por defecto).

### 1.3 Estado final `ENTREGADO` y enriquecimiento JSON del KDS (Mejoras #1, #2, #3, #6)
- **Archivos:**
  - `App/backend/src/main/java/com/percy/cursos/model/DetallePedido.java`
  - `App/backend/src/main/java/com/percy/cursos/dto/CambiarEstadoDetalleRequest.java`
  - `App/backend/src/main/java/com/percy/cursos/repository/DetallePedidoRepository.java`
  - `App/backend/src/main/java/com/percy/cursos/repository/PedidoRepository.java`
  - `App/backend/src/main/java/com/percy/cursos/service/PedidoService.java`
  - `App/backend/src/main/java/com/percy/cursos/controller/PedidoController.java`
- **Cambios:**
  1. En `DetallePedido.java`, agregar 3 getters calculados para que el frontend KDS no haga consultas extra:
     - `public String getPedidoEstado()` → `pedido != null ? pedido.getEstado() : null` (permite mostrar badge **`✓ PAGADO`** en Barra para ventas directas en mostrador).
     - `public String getReferenciaCliente()` → `pedido != null ? pedido.getReferenciaCliente() : null`.
     - `public String getEstacion()` → `(producto != null && producto.getCategoria() != null) ? producto.getCategoria().getEstacion() : "BARRA"`.
  2. En `CambiarEstadoDetalleRequest.java`, actualizar mensaje de validación para incluir `ENTREGADO`.
  3. En `PedidoService.java`:
     - Actualizar `cambiarEstadoPreparacion(Integer detalleId, String nuevoEstado)`:
       - Permitir `"PENDIENTE", "EN_PREPARACION", "LISTO", "ENTREGADO"`.
       - Rechazar modificar ítems que ya estén `"ANULADO"` o pertenecientes a una comanda `"ANULADO"` (`409 Conflict`).
     - Agregar `marcarEntregado(Integer detalleId)`:
       - Busca el `DetallePedido`; si está `"ENTREGADO"` devolverlo idempotentemente o lanzar `409`; si está `"ANULADO"` o no está en `"LISTO"`, lanzar `ConflictException("Solo se pueden entregar ítems que ya estén marcados como LISTO en barra/cocina")`.
       - Cambia `estadoPreparacion` a `"ENTREGADO"`, guarda y ejecuta `sincronizarEstadoPedido(padre)`.
     - Agregar `entregarTodosListos(Integer pedidoId)`:
       - Carga el `Pedido`; si está `"ANULADO"` lanza `ConflictException`.
       - Marca como `"ENTREGADO"` todos los detalles del pedido cuyo estado sea `"LISTO"`. Si no había ninguno en `"LISTO"`, lanza `ConflictException("No hay ítems listos pendientes de entrega en esta comanda")`.
       - Ejecuta `sincronizarEstadoPedido(pedido)` y guarda.
     - Actualizar `sincronizarEstadoPedido(Pedido pedido)` (sin tocar comandas `PAGADO` ni `ANULADO`):
       - Si todos los detalles están `"ENTREGADO"` → `pedido.setEstado("ENTREGADO")`.
       - Si todos los detalles están en `{"LISTO", "ENTREGADO"}` → `pedido.setEstado("LISTO")`.
       - Si alguno está en `{"EN_PREPARACION", "LISTO", "ENTREGADO"}` → `pedido.setEstado("EN_PREPARACION")`.
       - Si no → `pedido.setEstado("PENDIENTE")`.
     - Verificar `DetallePedidoRepository`:
       - `findColaBarraFifo()` ya filtra `IN ('PENDIENTE', 'EN_PREPARACION')` y `findListosRecientes(...)` filtra `= 'LISTO'`. Por lo tanto, al pasar a `ENTREGADO`, el ticket sale automáticamente de la cola activa del KDS sin tocar consultas SQL.
  4. En `PedidoRepository.java` y `PedidoService.java`, agregar consulta consolidada para `/mesas` (evita N+1 HTTP):
     ```java
     @Query("SELECT p FROM Pedido p WHERE p.mesa IS NOT NULL AND p.estado NOT IN ('PAGADO', 'ANULADO')")
     List<Pedido> findActivosEnMesas();
     ```
     Exponer en `PedidoController`:
     - `GET /api/v1/pedidos/mesas/activos` (autenticado, devuelve `List<Pedido>`).
     - `PATCH /api/v1/pedidos/detalles/{detalleId}/entregar` con `@PreAuthorize("hasAnyRole('MESERO', 'BARTENDER', 'ADMIN')")`.
     - `PATCH /api/v1/pedidos/{pedidoId}/entregar-listos` con `@PreAuthorize("hasAnyRole('MESERO', 'BARTENDER', 'ADMIN')")`.

### 1.4 Candado de cierre de turno con cuentas pendientes (Mejora #8)
- **Archivos:**
  - `App/backend/src/main/java/com/percy/cursos/dto/CierreCajaRequest.java`
  - `App/backend/src/main/java/com/percy/cursos/dto/ResumenPendientesCajaDTO.java` *(nuevo)*
  - `App/backend/src/main/java/com/percy/cursos/service/TurnoCajaService.java`
  - `App/backend/src/main/java/com/percy/cursos/controller/CajaController.java`
- **Cambios:**
  1. En `CierreCajaRequest.java`, agregar `private Boolean forzarCierre = false;` (nullable/default `false`, 100% retrocompatible con clientes que solo envían `conteoEfectivoCiego`).
  2. Crear `ResumenPendientesCajaDTO` con campos: `int mesasAbiertas`, `int ventasRapidasPendientes`, `List<String> detalleCuentas` (ej. `["Mesa 01 (S/ 45.00)", "Venta Rápida #5 · Juan (S/ 22.00)"]`).
  3. En `TurnoCajaService.java`, inyectar `MesaRepository` y `PedidoRepository`:
     - Agregar `obtenerResumenPendientes()`: cuenta mesas cuyo estado `!= "LIBRE"` (o pedidos activos en mesa) y `pedidoRepository.findVentasRapidasPendientes()`.
     - En `cerrarTurnoConArqueoCiego(CierreCajaRequest req)`: consultar `obtenerResumenPendientes()`. Si `(mesasAbiertas > 0 || ventasRapidasPendientes > 0)` y `!Boolean.TRUE.equals(req.getForzarCierre())`, lanzar `ConflictException("Aún hay cuentas pendientes por liquidar (" + mesasAbiertas + " mesas abiertas, " + ventasRapidasPendientes + " ventas rápidas). Cóbralas antes de cerrar o confirma el cierre forzado.")`.
  4. En `CajaController.java`, agregar:
     - `GET /api/v1/caja/resumen-pendientes` con `@PreAuthorize("hasAnyRole('ADMIN', 'CAJERO')")`.

### 1.5 Pruebas E2E y OpenAPI de Fase 1
- **Archivos:**
  - `App/backend/src/test/java/com/percy/cursos/integration/JaranaBarFlujoE2ETest.java`
  - `App/docs/openapi-jaranabar.json`
- **Cambios:**
  1. En `JaranaBarFlujoE2ETest`:
     - En el test #10 (`testVentaRapidaKFusionYProteccionLiberar`), enviar `"forzarCierre": true` al cerrar el turno final (ya que `m2` queda abierta en ese test), o primero verificar que sin `forzarCierre` devuelve `409` y luego cerrar con `forzarCierre: true` (`200`).
     - Agregar **Test #11**: flujo completo de `ENTREGADO` (Mesero intenta entregar `PENDIENTE` → `409`; Bartender marca `LISTO` → Mesero entrega con `PATCH /detalles/{id}/entregar` → `200`, estado `ENTREGADO`, desaparece de `/barra/fifo`, comanda queda `ENTREGADO`; `GET /pedidos/mesas/activos` incluye la mesa; estación `COCINA` en `Piqueos y Tapas`).
     - Agregar **Test #12**: Venta Directa en Mostrador (`POST /ventas/cobrar` con `pedidoId: null`, `itemsDirectos`, `referenciaCliente: "Mostrador - Luis"`) → crea venta `201`, aparece en `/barra/fifo` con `pedidoEstado: "PAGADO"` y `referenciaCliente: "Mostrador - Luis"`, luego Bartender marca `LISTO` y `ENTREGADO`.
  2. Actualizar `App/docs/openapi-jaranabar.json` (o regenerarlo al final de la Fase 1) con los 3 endpoints nuevos y campos nuevos.
- **Gate de verificación Fase 1:**
  ```powershell
  .\App\backend\mvnw.cmd -f App\backend\pom.xml test -B
  ```
  Deben pasar **100% de las pruebas** (13/13) antes de pasar a Fase 2.

---

## Fase 2 — Frontend: Aterrizaje Inteligente por Rol y Navegación Limpia (Mejora #9)

> **Objetivo:** Que cada rol entre directo a su estación de trabajo real y nunca vea pantallas llenas de recuadros grises *"Visible solo para el Administrador"*, garantizando cero bucles de redirección.

### 2.1 Centralizar ruta inicial por rol en `AuthService`
- **Archivo:** `App/frontend/src/app/services/auth.service.ts`
- **Cambios:** Agregar método público:
  ```ts
  rutaInicialPorRol(): string {
    switch (this.rolActual()) {
      case 'ROLE_ADMIN': return '/dashboard';
      case 'ROLE_MESERO': return '/mesas';
      case 'ROLE_BARTENDER': return '/barra';
      case 'ROLE_CAJERO': return '/caja';
      default: return '/login';
    }
  }

  puedeAccederARuta(url: string): boolean {
    const base = url.split('?')[0];
    if (this.esAdmin()) return true;
    if (base.startsWith('/mesas') || base.startsWith('/comandas')) return this.esMesero() || this.esCajero();
    if (base.startsWith('/barra')) return this.esBartender();
    if (base.startsWith('/caja')) return this.esCajero();
    return false;
  }
  ```

### 2.2 Guards, Rutas, Login, Navbar y 404 sin bucles infinitos
- **Archivos:**
  - `App/frontend/src/app/guards/role-guard.ts`
  - `App/frontend/src/app/guards/admin-guard.ts`
  - `App/frontend/src/app/guards/home-redirect-guard.ts` *(nuevo, o función inline en `app.routes.ts`)*
  - `App/frontend/src/app/app.routes.ts`
  - `App/frontend/src/app/pages/login/login.ts`
  - `App/frontend/src/app/app.html`
  - `App/frontend/src/app/pages/no-encontrado/no-encontrado.ts` y `no-encontrado.html`
- **Cambios:**
  1. **`role-guard.ts` y `admin-guard.ts`:** Cuando el usuario está autenticado pero no tiene permisos para la ruta, redirigir a `router.createUrlTree([auth.rutaInicialPorRol()])` (NO a `'/dashboard'`, para evitar bucle infinito).
  2. **`app.routes.ts`:**
     - Ruta `''`: usar guard que redirige a `auth.sesionVigente() ? auth.rutaInicialPorRol() : '/login'`.
     - Ruta `'dashboard'`: proteger con `canActivate: [authGuard, adminGuard]` (el Panel Ejecutivo financiero es exclusivo del Administrador).
     - Mantener:
       - `mesas` y `comandas`: `roleGuard(['ROLE_ADMIN', 'ROLE_MESERO', 'ROLE_CAJERO'])`
       - `barra`: `roleGuard(['ROLE_ADMIN', 'ROLE_BARTENDER'])`
       - `caja`: `roleGuard(['ROLE_ADMIN', 'ROLE_CAJERO'])`
       - `inventario` y `usuarios`: `[authGuard, adminGuard]`
  3. **`login.ts`:** En `destino()`:
     ```ts
     private destino(): string {
       const r = this.returnUrl();
       if (r && r.startsWith('/') && !r.startsWith('//') && this.auth.puedeAccederARuta(r)) {
         return r;
       }
       return this.auth.rutaInicialPorRol();
     }
     ```
  4. **`app.html`:**
     - Enlace del logo (`JaranaBar`): apuntar a `[routerLink]="auth.logueado() ? auth.rutaInicialPorRol() : '/login'"`.
     - Enlace `📊 Panel` (`/dashboard`): mostrar únicamente dentro de `@if (auth.esAdmin())`.
  5. **`no-encontrado.ts` / `no-encontrado.html`:** Inyectar `AuthService` y hacer que el botón *"Volver al inicio"* lleve a `auth.logueado() ? auth.rutaInicialPorRol() : '/login'`.
- **Gate de verificación Fase 2:** `npm --prefix App/frontend run build` sin errores. Verificar mentalmente los 4 roles al iniciar sesión y al intentar navegar a una ruta prohibida (ningún rol debe caer en loop ni ver cajas censuradas).

---

## Fase 3 — Frontend: Salón Unificado, Comandas Limpias y KDS con Estaciones y Despacho (Mejoras #1, #2, #3, #4, #5, #7, #10-Mesas)

> **Objetivo:** Cerrar de punta a punta el ciclo operativo Mesero ↔ Barra/Cocina sin recargas manuales, sin pedidos huérfanos y con un solo clic para gestionar cualquier mesa.

### 3.1 Actualizar modelos y servicios Frontend
- **Archivos:**
  - `App/frontend/src/app/models/categoria.model.ts` (agregar `estacion?: 'BARRA' | 'COCINA' | string`)
  - `App/frontend/src/app/models/detalle-pedido.model.ts` (agregar `'ENTREGADO'` a `EstadoPreparacion`, más `pedidoEstado?: string | null`, `referenciaCliente?: string | null`, `estacion?: 'BARRA' | 'COCINA' | string | null`)
  - `App/frontend/src/app/models/pedido.model.ts` (agregar `'ENTREGADO'` a `EstadoPedido`, más `referenciaCliente?: string | null` en `Pedido` y `CrearPedidoRequest`)
  - `App/frontend/src/app/models/venta.model.ts` (agregar `referenciaCliente?: string | null` en `CobrarVentaRequest`)
  - `App/frontend/src/app/models/turno-caja.model.ts` (agregar `forzarCierre?: boolean` en `CierreCajaRequest` y nueva interfaz `ResumenPendientesCaja`)
  - `App/frontend/src/app/services/pedido.service.ts` (agregar `listarActivosEnMesas()`, `marcarEntregado(detalleId)`, `entregarTodosListos(pedidoId)`)
  - `App/frontend/src/app/services/caja.service.ts` (agregar `obtenerResumenPendientes()`)

### 3.2 Pantalla KDS de Barra / Cocina (`barra.ts`, `barra.html`, `barra.css`) — Mejoras #1, #3, #6
- **Cambios:**
  1. **Filtro de estación:** Agregar signal `estacionFiltro = signal<'TODAS' | 'BARRA' | 'COCINA'>('TODAS')` con selector rápido arriba:
     - `Todas` | `🍸 Solo Barra` | `🍔 Solo Cocina`
     - Los contadores de métricas (`En Cola`, `Pendientes`, `En Preparación`, `Listos`) se calculan sobre la estación seleccionada para que cocina y barra vean sus propios números reales.
  2. **Etiqueta de origen y estado de pago:**
     - En `destino(item)`:
       - Si tiene `mesaNumero` → `🪑 Mesa 01`
       - Si es sin mesa → `⚡ Mostrador` + (si tiene `referenciaCliente`, mostrar `· ${item.referenciaCliente}`, si no `#${item.pedidoId}`).
     - Si `item.pedidoEstado === 'PAGADO'`, mostrar pill verde destacado **`✓ PAGADO · ENTREGAR`** en la cabecera del ticket.
     - Mostrar chip sutil de estación (`🍸 BARRA` o `🍔 COCINA`).
  3. **Botón final de Despacho (`LISTO → ENTREGADO`):**
     - En el pie de la tarjeta cuando `item.estadoPreparacion === 'LISTO'`: reemplazar el texto estático `"✓ Listo para despacho por el mesero"` por el botón activo **`✓ Despachar / Entregar`** que llama a `pedidoService.marcarEntregado(item.id)` (con bloqueo en `procesandoIds`), elimina la tarjeta de la cola activa y muestra notificación `✓ <Producto> entregado al cliente/mesero`.
  4. **Polling responsable:** En `setInterval` de 10 s, agregar `if (!document.hidden) this.cargarColaBarra(true);`.

### 3.3 Salón de Mesas Unificado + Alertas en Vivo (`mesas.ts`, `mesas.html`, `mesas.css`) — Mejoras #1, #2, #4, #5, #10
- **Cambios:**
  1. **Carga consolidada + Auto-polling cada 8 segundos:**
     - Implementar `OnDestroy` y `setInterval` cada `8000 ms` (solo si `!document.hidden && !this.cargando()`).
     - En `cargarMesas(silencioso = false)`, ejecutar en paralelo (`forkJoin`): `mesaService.listarTodas()` + `pedidoService.listarActivosEnMesas()`.
     - Guardar un mapa reactivo `pedidosPorMesa = computed<Map<number, Pedido>>(...)` indexado por `pedido.mesa.id`.
     - Mostrar indicador `● En Vivo (8s)` en la cabecera junto a `Refrescar`.
  2. **Badge de tragos listos + total acumulado en cada tarjeta de mesa:**
     - Para mesas `OCUPADA` o `PIDIENDO_CUENTA`, mostrar directamente en la tarjeta:
       - Total acumulado (`S/ XX.XX`) y cantidad de ítems.
       - Si la mesa tiene ítems en estado `LISTO`, mostrar una insignia destacada con pulso suave: **`🍸 N listo(s) en barra`** (o `🍽️ N listo(s) para recoger`).
  3. **Simplificación de Mesa `LIBRE` (Mejora #5):**
     - Botón primario verde en mesa `LIBRE`: **`📝 Tomar Pedido`** → navega a `/comandas?mesaId=X` (la mesa se abre automáticamente a `OCUPADA` al enviar la primera comanda).
     - Botón secundario discreto: `Abrir sin pedido` (mantiene `abrirMesa(m)` por si se sientan antes de ordenar).
  4. **Panel / Modal de Detalle Vivo al tocar una mesa ocupada (Mejora #4):**
     - Agregar `mesaDetalleId = signal<number | null>(null)` y `mesaDetalle = computed(...)` + `pedidoDetalle = computed(...)` (al depender del ID y de `mesas()`/`pedidosPorMesa()`, ¡el modal se actualiza solo cada 8s en tiempo real!).
     - Al hacer clic en una tarjeta ocupada o en el botón **`👁 Ver Cuenta`**, abrir el modal con:
       - Cabecera: nombre de mesa, estado, comensales, total acumulado.
       - Banner rápido si hay ítems `LISTO`: botón **`✓ Entregar todos los listos (N)`** (`pedidoService.entregarTodosListos(pedido.id)`).
       - Tabla/lista de ítems con su estado (`PENDIENTE`, `EN_PREPARACION`, `LISTO`, `ENTREGADO`), notas de preparación y, para cada ítem `LISTO`, botón puntual **`✓ Entregar`** (`pedidoService.marcarEntregado(d.id)`).
       - Barra de acciones integrada:
         - **`➕ Agregar Ronda`** (`/comandas?mesaId=X`)
         - **`🧾 Pedir Pre-Cuenta`** (solo si `OCUPADA`; usar `ventaService.obtenerPreCuentaPorMesa(m.id)` — `POST /v1/ventas/mesa/{id}/pre-cuenta` — para validar que tenga consumos antes de pasar a `PIDIENDO_CUENTA`)
         - **`💵 Ir a Cobrar`** (si `puedeCobrar()`, `/caja?mesaId=X`)
         - **`Trasladar`**, **`Fusionar`**, **`Liberar`** (solo si no tiene pedido activo).
       - Limpiar los botones excesivos de cada tarjeta en la cuadrícula para que se vea limpia y moderna (ej. `Ver Cuenta`, `+ Ronda`, y si hay listos el badge clickable).

### 3.4 Comandas sin Ventas Rápidas Accidentales (`comandas.ts`, `comandas.html`, `comandas.css`) — Mejora #7
- **Cambios:**
  1. Agregar modo explícito `modoSinMesa = signal<boolean>(false)` y `referenciaCliente = signal<string>('')`.
  2. Por defecto (`modoSinMesa() === false`), el `<select id="selectMesa">` muestra `<option [ngValue]="null">-- Selecciona una mesa --</option>` seguido de todas las mesas. Ya **NO** ofrece *"Venta Rápida"* por defecto.
  3. Si el usuario quiere crear un pedido sin mesa para pagar después (ej. cliente parado en barra), debe pulsar un switch/botón explícito **`⚡ Pedido en Barra (Sin Mesa)`**, lo cual oculta el selector de mesas y muestra el campo obligatorio **`Nombre / Referencia del cliente`** (placeholder: `"Ej. Barra - Carlos / Polo negro"`).
  4. En `enviarComanda()`:
     - Si `!modoSinMesa() && !mesaSeleccionadaId()` → mostrar aviso `"Selecciona una mesa destino antes de enviar la comanda."` y abortar.
     - Si `modoSinMesa() && !referenciaCliente().trim()` → mostrar aviso `"Ingresa un nombre o referencia del cliente para pedidos sin mesa."` y abortar.
     - Enviar `referenciaCliente: this.modoSinMesa() ? this.referenciaCliente().trim() : undefined`.
     - Al enviar con éxito en modo sin mesa, limpiar `referenciaCliente`.
  5. En el bloque `comandaActivaMesa` (columna derecha), mostrar también badge visual de estado (`PENDIENTE`, `EN_PREPARACION`, `LISTO`, `ENTREGADO`) y permitir botón **`✓ Entregar`** inline en ítems `LISTO`.
- **Gate de verificación Fase 3:** `npm --prefix App/frontend run build` sin errores y `npm --prefix App/frontend test -- --watch=false` 100% verde.

---

## Fase 4 — Frontend: Caja POS Profesional — Venta en Mostrador, Candados y Auto-Sync (Mejoras #6, #8, #10-Caja)

> **Objetivo:** Permitir cobrar en mostrador en 1 solo paso sin saltar por `Pedidos`, blindar cobros y cierres contra errores humanos, y mantener Caja sincronizada en vivo.

### 4.1 Pestaña "⚡ Venta Directa en Mostrador" en `Caja` (`caja.ts`, `caja.html`, `caja.css`) — Mejora #6
- **Cambios:**
  1. Cuando `cajaAbierta()` es `true`, mostrar selector superior de modo POS:
     - **`🪑 Cobrar Mesa / Comanda`** (`modoPos() === 'CUENTA'`)
     - **`⚡ Venta Directa en Mostrador`** (`modoPos() === 'MOSTRADOR'`)
  2. Cargar catálogo disponible (`productoService.listarDisponibles()` + `categoriaService.listarActivas()`) al abrir Caja o entrar a `MOSTRADOR`.
  3. En modo `MOSTRADOR`:
     - Columna izquierda: buscador rápido + chips de categorías + cuadrícula compacta de productos disponibles con precio y stock + campo opcional **`Nombre / Referencia (para Barra)`** (placeholder `"Ej. Cliente Barra / Para llevar"`, default `"Mostrador"`) + mini-carrito con controles `- / + / ×` y notas opcionales, respetando el límite de `stockActual`.
     - Columna derecha: **reutilizar exactamente la misma pasarela de pago** (`BOLETA` / `TICKET_VENTA`, `EFECTIVO` con billetes rápidos y vuelto, `YAPE`, `PLIN`, `TARJETA`, `MIXTO` con redondeo a centavos!).
     - Unificar `totalPagar = computed(() => this.modoPos() === 'MOSTRADOR' ? this.totalMostrador() : (this.preCuenta()?.totalAcumulado ?? 0))` y sincronizar automáticamente `efectivoRecibido` cuando cambia el carrito de mostrador (si está en modo efectivo/exacto).
     - En `procesarCobro()`:
       - Si `modoPos() === 'MOSTRADOR'`, construir `CobrarVentaRequest` con `pedidoId: null`, `itemsDirectos: [...]`, `referenciaCliente: this.refMostrador().trim() || 'Mostrador'`, `tipoComprobante`, `pagos`.
       - Al recibir `201 Created`: mostrar modal del comprobante imprimible, limpiar carrito de mostrador y referencias, recargar `productosDisponibles()`, `verificarTurnoCaja()`, `cargarCuentas()` y `cargarVentasRecientes()`.
       - Notificación clara: `✓ Venta en mostrador cobrada (${venta.serieComprobante}-${venta.numeroComprobante}). Enviada a Barra como PAGADO.`

### 4.2 Candados Anti-Errores al Cobrar y al Cerrar Turno — Mejora #8
- **Cambios:**
  1. **Antes de cobrar una mesa/comanda (`modoPos() === 'CUENTA'`):**
     - Computar `itemsEnColaCobro` (`PENDIENTE` o `EN_PREPARACION`) e `itemsListosSinEntregarCobro` (`LISTO`) a partir de `preCuenta()?.detalles`.
     - Mostrar una alerta visual dentro del detalle de la pre-cuenta cuando haya ítems sin entregar:
       - Rojo/ámbar si hay ítems en `PENDIENTE`/`EN_PREPARACION`: `⚠️ Hay X producto(s) aún en preparación en barra/cocina.`
       - Azul/verde si hay ítems en `LISTO`: `ℹ️ Hay X producto(s) listos esperando ser entregados.`
     - En `procesarCobro()`, si `modoPos() === 'CUENTA'` y `itemsEnColaCobro().length > 0`, abrir un modal de confirmación limpio (o confirmación explícita) indicando qué ítems aún no están listos antes de ejecutar `ventaService.cobrarCuenta(req)`.
  2. **Antes de cerrar turno de caja:**
     - Al hacer clic en `🔒 Cerrar Turno (Arqueo Ciego)`, llamar a `cajaService.obtenerResumenPendientes()` y guardar el resultado en `pendientesCierre = signal<ResumenPendientesCaja | null>(null)` y resetear `confirmarCierreForzado = signal<boolean>(false)`.
     - Dentro de `modalCierre`:
       - Si `pendientesCierre()` reporta `mesasAbiertas > 0 || ventasRapidasPendientes > 0`, mostrar un recuadro de advertencia listando las cuentas abiertas (`detalleCuentas`) y un checkbox obligatorio: *"Entiendo que quedarán cuentas abiertas fuera de este turno y confirmo el cierre."*
       - Deshabilitar el botón `Liquidar y Cerrar Turno` mientras existan cuentas pendientes y el checkbox no esté marcado.
       - Enviar `{ conteoEfectivoCiego: conteo, forzarCierre: this.confirmarCierreForzado() }` a `cajaService.cerrarTurno(...)`.
  3. **Mostrar `referenciaCliente` en el selector de ventas rápidas:**
     - En `<option [ngValue]="'V:' + vr.id">`, mostrar `⚡ Venta Rápida #{{ vr.id }}{{ vr.referenciaCliente ? ' · ' + vr.referenciaCliente : '' }} (S/ {{ vr.totalAcumulado.toFixed(2) }})`.

### 4.3 Auto-actualización silenciosa en vivo en `Caja` — Mejora #10
- **Cambios:**
  - Implementar `OnDestroy` y `setInterval` cada `10000 ms`:
    - Si `document.hidden || !this.cajaAbierta() || this.cobrando() || this.modalCierre() || this.modalApertura()`, saltar el ciclo.
    - Refrescar silenciosamente `mesas`, `ventasRapidas` y `ventasRecientes` **SIN** tocar `efectivoRecibido`, `montoEfectivo`, `montoYape`, `montoTarjeta`, `referenciaYape`, `referenciaTarjeta` ni el carrito de mostrador.
    - Mostrar indicador `● En Vivo (10s)` en la cabecera de Caja.
- **Gate de verificación Fase 4:** `npm --prefix App/frontend run build` y `npm --prefix App/frontend test -- --watch=false` 100% verdes.

---

## Fase 5 — Administración Completa: Inventario CRUD, Edición de Usuarios y `.env` Docker (Mejoras #11 y #12)

> **Objetivo:** Conectar todos los endpoints CRUD de Inventario que ya existen en el backend, pulir la edición de usuarios en frontend y dejar `.env` listo para Docker sin abortos de arranque.

### 5.1 Edición completa en `Inventario` (`inventario.ts`, `inventario.html`, `inventario.css`) — Mejora #11
- **Cambios:**
  1. **Productos (`stock` tab):**
     - Agregar `productoEditandoId = signal<number | null>(null)`.
     - Métodos `abrirModalNuevoProducto()` y `abrirModalEditarProducto(p: Producto)` que precargan `nuevoProd` con los datos del producto seleccionado.
     - En `guardarProducto()`: si `productoEditandoId()` es `null` llama a `productoService.crear(payload)`; si tiene ID llama a `productoService.actualizar(id, payload)` (preservando `disponible` actual salvo que `stockActual === 0`).
     - En la tabla de existencias, agregar botón **`✏️ Editar`** junto a `Ajustar Stock` y `Agotar/Activar`.
  2. **Nueva pestaña `🏷️ Categorías` (`pestana = signal<'stock' | 'categorias' | 'compras' | 'mermas' | 'proveedores'>('stock')`):**
     - Cargar todas las categorías con `categoriaService.listarTodas()` en `categoriasTodas = signal<Categoria[]>([])` (mantener `categoriasActivas` para el selector de crear/editar producto).
     - Tabla de categorías: `Nombre`, `Descripción`, `Estación` (badge `🍸 BARRA` / `🍔 COCINA`), `Estado` (`ACTIVA` / `INACTIVA`), `Acciones` (`✏️ Editar`, `Desactivar / Activar`).
     - Modal crear/editar categoría con campos: `nombre`, `descripcion`, `estacion` (`BARRA` | `COCINA`), conectado a `categoriaService.crear(...)` y `categoriaService.actualizar(...)`, más toggle `categoriaService.cambiarEstado(id, !c.activo)`.
  3. **Proveedores (`proveedores` tab):**
     - Agregar `proveedorEditandoId = signal<number | null>(null)`.
     - En la tabla de proveedores, agregar columna `Acciones` con botones **`✏️ Editar`** (reutiliza modal Proveedor llamando a `proveedorService.actualizar(id, dto)`) y **`🗑 Eliminar`** (pide confirmación y llama a `proveedorService.eliminar(id)`, mostrando el `409` del backend vía `extraerErrorApi` si tiene compras registradas).

### 5.2 Modal completo de Edición de Usuarios (`usuarios.ts`, `usuarios.html`) — Mejora #12
- **Cambios:**
  1. En `usuarios.ts`:
     - En `guardarUsuario()` (creación): validar en UI `raw.password.length >= 6` antes de enviar.
     - En modal de edición (`usuarioEditando`), agregar signals `editNombre = signal<string>('')` y `editPassword = signal<string>('')` (además de `editRol` y `editPin`).
     - En `abrirModalEditar(u)`: inicializar `editNombre.set(u.nombreCompleto)`, `editRol.set(u.rol)`, `editPassword.set('')`, `editPin.set('')`.
     - En `confirmarEdicion()`:
       - Validar `editNombre().trim()` no vacío.
       - Si `editPassword().trim()` no está vacío, validar longitud `>= 6` y asignarlo a `dto.password`; si está en blanco, omitirlo (el backend conserva la contraseña actual).
       - Usar `extraerErrorApi` consistentemente en los `error:` de `usuarios.ts`.
  2. En `usuarios.html`: agregar en el modal de edición los inputs `Nombre y Apellidos` y `Nueva Contraseña (opcional, dejar en blanco para mantener actual)`.

### 5.3 Actualizar `App/.env` para entorno Docker local — Mejora #12
- **Archivo:** `App/.env` (gitignored, solo pruebas locales / demo).
- **Cambios:** Agregar las 3 variables nuevas requeridas por `DataInitializer` y `application-prod.properties`:
  ```env
  APP_ADMIN_PASSWORD=admin123
  APP_ADMIN_PIN=1111
  APP_SEED_DEMO=true
  ```
  *(Mantener `App/.env.example` con placeholders seguros y `APP_SEED_DEMO=false` para despliegue real).*

- **Gate de verificación Fase 5:** `npm --prefix App/frontend run build` y `npm --prefix App/frontend test -- --watch=false` 100% verdes.

---

## Fase 6 — Verificación Integral E2E, Pruebas en Vivo y Reconstrucción Docker

> **Objetivo:** Validar que backend, frontend, pruebas automatizadas y contenedores Docker funcionen juntos sin un solo error ni regresión.

### 6.1 Suite automatizada
1. Backend (Maven + Spring Boot E2E):
   ```powershell
   .\App\backend\mvnw.cmd -f App\backend\pom.xml test -B
   ```
   - Verificar que todas las pruebas (13/13) pasen en verde.
2. Frontend (unit tests + producción build):
   ```powershell
   npm --prefix App/frontend test -- --watch=false
   npm --prefix App/frontend run build
   ```
   - Verificar 0 errores de TypeScript/templates y tests en verde.

### 6.2 Reconstrucción y humo en Docker Compose
> **Nota importante para Windows:** `App/frontend/Dockerfile` empaqueta la carpeta ya compilada `App/frontend/dist/jaranabar-frontend/browser` en `nginx:1.27-alpine`, por lo que **SIEMPRE** debe ejecutarse `npm --prefix App/frontend run build` ANTES de `docker compose up -d --build`.

```powershell
docker compose -f App/docker-compose.yml --env-file App/.env up -d --build
```

### 6.3 Checklist de Smoke Test E2E (recorrer los 4 roles)
1. **Login por Rol (Mejora #9):**
   - `mesero1` (PIN `2222`) → aterriza en `/mesas`, no ve `Panel`, `Caja`, `Inventario` ni `Personal`.
   - `bartender1` (PIN `3333`) → aterriza en `/barra`.
   - `cajero1` (PIN `4444`) → aterriza en `/caja`, totales del turno abierto siguen diciendo `Oculto (arqueo ciego)`.
   - `admin` (`admin123`) → aterriza en `/dashboard` y ve todos los módulos y finanzas.
2. **Salón + Auto-apertura + Despacho `ENTREGADO` + Estaciones (Mejoras #1, #2, #3, #4, #5, #7, #10):**
   - Desde `/mesas`, tocar `Tomar Pedido` en `Mesa 01` (`LIBRE`), pedir `1x Pisco Sour` (`BARRA`) y `1x Alitas BBQ` (`COCINA`) → `Mesa 01` pasa a `OCUPADA` automáticamente.
   - En `/comandas` sin `mesaId`, comprobar que exige elegir mesa (no manda Venta Rápida por accidente); probar toggle `Pedido en Barra` exigiendo referencia.
   - En `/barra`, comprobar filtros `Solo Barra` vs `Solo Cocina`. Marcar `Pisco Sour` como `EN_PREPARACION` → `LISTO`.
   - En `/mesas` (sin pulsar refrescar, esperar ≤8s), verificar que `Mesa 01` muestra **`🍸 1 listo en barra`**.
   - Abrir detalle de `Mesa 01`, pulsar `✓ Entregar` (o `✓ Entregar todos`) → el ítem pasa a `ENTREGADO`, desaparece de la cola KDS y desaparece el badge en la mesa.
3. **Caja POS: Venta en Mostrador + Candados (Mejoras #6, #8, #10):**
   - En `/caja`, abrir turno, cambiar a pestaña `⚡ Venta Directa en Mostrador`, vender `1x Cerveza Corona` con referencia `"Mostrador - Ana"` en `YAPE` → emite ticket y aparece en `/barra` con badge `✓ PAGADO · ENTREGAR`.
   - Seleccionar `Mesa 01` (que aún tiene las Alitas en `PENDIENTE`) → confirmar que sale alerta de ítems en preparación antes de cobrar.
   - Intentar cerrar turno mientras queda una mesa ocupada → verificar aviso de cuentas pendientes y bloqueo si no se marca confirmación (`409` sin `forzarCierre`, `200` tras confirmar o tras cobrar la mesa).
4. **Administración (Mejoras #11 y #12):**
   - En `/inventario`: editar precio de un producto, crear/editar una categoría asignando `COCINA`, editar un proveedor e intentar borrar uno con compras (`409` claro) vs uno sin compras (`204`).
   - En `/usuarios`: editar nombre y rol de un empleado dejando contraseña y PIN en blanco → guarda sin pedir contraseña y el empleado sigue pudiendo iniciar sesión con su clave anterior.
5. **OpenAPI y Swagger:** Comprobar `http://localhost:8081/swagger-ui/index.html` y sincronizar `App/docs/openapi-jaranabar.json` si hubo algún ajuste final.
