# frontend09 — Semana 9 (Angular 22)

Base: `frontend08` + integración E2E, manejo de errores y pruebas. Cambios de la semana 9 al final (sección 5).

Servicios + HttpClient, rutas, Signal Forms y login JWT contra el backend de la Semana 5 (`backend09`).

## 0. Requisitos
- Node **20.19+ o 22+** (probado con 22.23.3) y npm 10. Node 16 NO sirve para Angular 22.
- Backend `backend09` corriendo en `http://localhost:8080` (`./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`; sin el perfil `dev` exige la variable `JWT_SECRET`), con `cors.allowed-origin=http://localhost:4200`.
- Usuarios de prueba (DataInitializer, solo con el perfil `dev`): `admin / admin123` (ROLE_ADMIN), `user / user123` (ROLE_USER).

## 1. Lista de comandos (en orden)

```bash
# 1) Crear el proyecto (CLI 22.x)
npx -y @angular/cli@22 new frontend09 --style=css --routing --ssr=false --skip-git --skip-tests --ai-config=none --defaults
cd frontend09

# 2) Modelos (interfaces TypeScript)
ng generate interface models/curso
ng generate interface models/auth

# 3) Entornos (crea src/environments/ y registra fileReplacements en angular.json)
ng generate environments

# 4) Servicios (@Service())
ng generate service services/curso --type=service
ng generate service services/auth --type=service
ng generate service services/notificacion --type=service

# 5) Interceptores funcionales
ng generate interceptor interceptors/auth
ng generate interceptor interceptors/error

# 6) Guard funcional
ng generate guard guards/auth        # al preguntar el tipo elige: CanActivate

# 7) Componentes (pantallas)
ng generate component pages/lista-cursos
ng generate component pages/detalle-curso
ng generate component pages/form-curso
ng generate component pages/login
ng generate component pages/no-encontrado

# 8) Ejecutar y compilar
ng serve                              # http://localhost:4200
ng build --configuration production   # salida en dist/frontend09
```

> `skipTests` ya queda activo en `angular.json`, por eso no se generan `.spec.ts`.
> Si `ng` no está instalado globalmente, antepón `npx` (ej. `npx ng generate ...`).
> La primera línea de cada archivo indica el comando con el que se creó.

## 2. Pasos para replicar la aplicación a mano

1. **Crear el proyecto** con el comando `ng new` del paso 1 y entrar a la carpeta.
2. **Entornos**: `ng generate environments` y en ambos archivos de `src/environments/` escribe
   `export const environment = { apiUrl: 'http://localhost:8080/api' };`
3. **Modelos** (`src/app/models/`):
   - `curso.ts`: interfaces `Curso {id, nombre, creditos}`, `CursoDTO {nombre, creditos}`, `ApiError {status, error, message, fieldErrors?}`.
   - `auth.ts`: interfaces `LoginRequest` y `AuthResponse {token, tokenType, username, rol}`.
4. **CursoService** (`services/curso.service.ts`): clase con `@Service()`, `inject(HttpClient)` y los métodos
   `listar`, `obtener`, `crear` (POST), `actualizar` (PUT), `eliminar` (DELETE) sobre `${environment.apiUrl}/cursos`.
5. **AuthService** (`services/auth.service.ts`): signal `_sesion` (leído de `localStorage`), `computed` `logueado` y `esAdmin`,
   `login()` (POST `/auth/login` + `tap` que guarda), `logout()`, `token()`.
6. **NotificacionService**: un signal `mensaje` con `mostrar()` y `limpiar()` para el banner.
7. **authInterceptor**: si hay token y la URL empieza con `environment.apiUrl`, clona el request con
   `setHeaders: { Authorization: 'Bearer ' + token }`.
8. **errorInterceptor**: con `catchError`: 401 (no login) → `logout()` + mensaje + `/login`; 403 → mensaje de acceso denegado; status 0 → mensaje de red/CORS; relanza con `throwError`.
9. **authGuard**: `CanActivateFn` que devuelve `true` si `logueado()`, o `createUrlTree(['/login'])`.
10. **app.config.ts**: `provideRouter(routes, withComponentInputBinding())` y
    `provideHttpClient(withInterceptors([authInterceptor, errorInterceptor]))`.
11. **app.routes.ts**: `''`→redirect a `cursos`; `cursos`; `cursos/nuevo` (authGuard); `cursos/:id/editar` (authGuard);
    `cursos/:id`; `login`; `**`. Las fijas van antes que las de parámetro.
12. **App** (`app.ts` / `app.html`): importa `RouterOutlet, RouterLink, RouterLinkActive`; barra con enlaces, botón Salir/Ingresar según `auth.logueado()`, banner `notif.mensaje()` y `<router-outlet />`.
13. **ListaCursos**: `servicio.listar().subscribe` en `ngOnInit`, signals `cursos/cargando/error`, `@for` con `track c.id`,
    `input<string>()` `creditos` (query param `?creditos=3`) para filtrar con `computed`, botón Eliminar visible solo si `esAdmin()`.
14. **DetalleCurso**: `id = input.required<string>()` (param de ruta) y `servicio.obtener(Number(id()))`.
15. **Login** (Signal Form): modelo `signal({username, password})`, `form(modelo, c => { required(...) })`,
    plantilla con `[formField]`, errores con `touched() && invalid()`, `AuthService.login()` y navegar a `/cursos`.
16. **FormCurso** (Signal Form crear/editar): modelo `signal({nombre:'', creditos:1})`; reglas `required`, `minLength(3)`, `min(creditos,1)`;
    `id = input<string>()`; en edición precarga con `obtener`; `submit(formCurso, async () => {...})` hace POST o PUT y navega;
    los `fieldErrors` del 400 se devuelven como errores de cada campo (`{kind, message, fieldTree}`).
17. **NoEncontrado**: mensaje 404 con enlace a `/cursos`.
18. **Estilos**: reglas simples en `src/styles.css`.
19. **Probar**: `ng serve`, abrir `http://localhost:4200`.

## 3. Checklist de verificación (pestaña Network de DevTools)
- `/cursos` → `GET /api/cursos` con 200 y datos reales.
- `/cursos/nuevo` sin sesión → redirige a `/login` (guard).
- Login `admin/admin123` → `POST /api/auth/login` 200; el token queda en `localStorage` (clave `sesion`).
- Crear curso → `POST /api/cursos` con header `Authorization: Bearer ...` y respuesta 201.
- Nombre vacío → el cliente bloquea el envío; con `creditos` inválido manipulado, el 400 del backend aparece junto al campo.
- Login como `user/user123` → el botón Eliminar no aparece; un DELETE manual responde 403 (banner "Acceso denegado").
- Token vencido/borrado → 401 → se cierra sesión y vuelve a `/login`.
- Backend apagado o CORS mal → status 0 → banner de red/CORS.

## 4. Notas
- Token en `localStorage` es solo por simplicidad del curso (riesgo XSS, ver Lectura 8.4); en producción valorar cookie HttpOnly.
- El guard mejora la experiencia; la seguridad real la imponen `SecurityFilterChain` y `@PreAuthorize` del backend.

## 5. Novedades de la Semana 9 (sobre frontend08)

1. **`AuthService.sesionVigente()`**: decodifica el claim `exp` del JWT; si venció cierra sesión. `leer()` descarta un token vencido al recargar.
2. **`authGuard`**: usa `sesionVigente()` y redirige a `/login?returnUrl=<ruta>`.
3. **`errorInterceptor`**: además de 401/403/0 maneja 5xx; en 401 conserva `returnUrl`. 400/404/409 los resuelve cada pantalla.
4. **`Login`**: `returnUrl = input<string>()`; tras el login vuelve a la ruta original (solo rutas internas, evita open redirect); muestra mensajes por 400/401/0.
5. **`ListaCursos`**: botón «Reintentar» y mensaje distinto para «sin conexión».
6. **Pruebas** (`ng test --watch=false`, Vitest + jsdom): `curso.service.spec.ts` e `interceptors.spec.ts` con `HttpTestingController`.
   Instalación: `npm install -D vitest jsdom`; `angular.json` agrega `"test": { "builder": "@angular/build:unit-test" }`.

## 6. Guion E2E a documentar (capturas)
1. `POST /api/auth/login` → 200 con token (Network → Payload/Response).
2. `GET /api/cursos` público → 200 con datos.
3. `POST /api/cursos` con `Authorization: Bearer` → 201; con nombre vacío → 400 y el mensaje junto al campo.
4. Como `user`: `DELETE` → 403 (banner). Como `admin`: 204.
5. Borrar `sesion` de `localStorage` o dejar vencer el token → acceso a `/cursos/nuevo` redirige a `/login?returnUrl=...`.
6. Apagar el backend → banner de red/CORS y «Reintentar» en la lista.
