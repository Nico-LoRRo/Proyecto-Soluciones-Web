import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { AuthService } from './services/auth.service';
import { adminGuard } from './guards/admin-guard';
import { authGuard } from './guards/auth-guard';
import { roleGuard } from './guards/role-guard';
import { seccionValida } from './guards/seccion-guard';
import { Login } from './pages/login/login';
import { Dashboard } from './pages/dashboard/dashboard';
import { Mesas } from './pages/mesas/mesas';
import { Comandas } from './pages/comandas/comandas';
import { Barra } from './pages/barra/barra';
import { Caja } from './pages/caja/caja';
import { CajaShell } from './pages/caja/caja-shell/caja-shell';
import { CajaComprobantes } from './pages/caja/comprobantes/caja-comprobantes';
import { CajaTurnos } from './pages/caja/turnos/caja-turnos';
import { Inventario, SECCIONES_INVENTARIO } from './pages/inventario/inventario';
import { SECCIONES_USUARIOS, Usuarios } from './pages/usuarios/usuarios';
import { NoEncontrado } from './pages/no-encontrado/no-encontrado';

export const routes: Routes = [
  // Inicio inteligente: cada rol aterriza en su estación de trabajo; sin sesión, al login
  {
    path: '',
    pathMatch: 'full',
    redirectTo: () => {
      const auth = inject(AuthService);
      return auth.sesionVigente() ? auth.rutaInicialPorRol() : '/login';
    },
  },
  { path: 'login', component: Login },
  // Panel Ejecutivo financiero: exclusivo del Administrador
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard, adminGuard] },
  { path: 'mesas', component: Mesas, canActivate: [roleGuard(['ROLE_ADMIN', 'ROLE_MESERO', 'ROLE_CAJERO'])] },
  { path: 'comandas', component: Comandas, canActivate: [roleGuard(['ROLE_ADMIN', 'ROLE_MESERO', 'ROLE_CAJERO'])] },
  { path: 'barra', component: Barra, canActivate: [roleGuard(['ROLE_ADMIN', 'ROLE_BARTENDER'])] },
  // Caja con sub-vistas: el guard del padre protege también a las rutas hijas
  {
    path: 'caja',
    component: CajaShell,
    canActivate: [roleGuard(['ROLE_ADMIN', 'ROLE_CAJERO'])],
    children: [
      { path: '', component: Caja },
      { path: 'comprobantes', component: CajaComprobantes },
      { path: 'turnos', component: CajaTurnos },
    ],
  },
  // Pestañas con dirección propia: /inventario/stock, /inventario/compras... (recargar no pierde la pestaña)
  {
    path: 'inventario',
    canActivate: [authGuard, adminGuard],
    children: [
      { path: ':seccion', component: Inventario, canMatch: [seccionValida(SECCIONES_INVENTARIO)] },
      { path: '**', redirectTo: 'stock' },
    ],
  },
  {
    path: 'usuarios',
    canActivate: [authGuard, adminGuard],
    children: [
      { path: ':seccion', component: Usuarios, canMatch: [seccionValida(SECCIONES_USUARIOS)] },
      { path: '**', redirectTo: 'personal' },
    ],
  },
  { path: '**', component: NoEncontrado },
];
