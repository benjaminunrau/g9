import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/guards';

export const routes: Routes = [
  {
    path: 'login',
    title: 'Ingresar · Inmobiliaria CRM',
    loadComponent: () => import('./features/login').then((m) => m.LoginComponent),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./features/shell').then((m) => m.ShellComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', title: 'Panel', loadComponent: () => import('./features/dashboard').then((m) => m.DashboardComponent) },
      { path: 'properties', title: 'Inmuebles', loadComponent: () => import('./features/property-list').then((m) => m.PropertyListComponent) },
      {
        path: 'properties/new',
        title: 'Nuevo inmueble',
        canActivate: [roleGuard('ADMIN')],
        loadComponent: () => import('./features/property-form').then((m) => m.PropertyFormComponent),
      },
      { path: 'properties/:id', title: 'Detalle del inmueble', loadComponent: () => import('./features/property-detail').then((m) => m.PropertyDetailComponent) },
      { path: 'properties/:id/edit', title: 'Editar inmueble', loadComponent: () => import('./features/property-form').then((m) => m.PropertyFormComponent) },
      { path: 'clients', title: 'Clientes', loadComponent: () => import('./features/client-list').then((m) => m.ClientListComponent) },
      { path: 'clients/new', title: 'Nuevo cliente', loadComponent: () => import('./features/client-form').then((m) => m.ClientFormComponent) },
      { path: 'clients/:id/edit', title: 'Editar cliente', loadComponent: () => import('./features/client-form').then((m) => m.ClientFormComponent) },
      {
        path: 'agents',
        title: 'Agentes',
        canActivate: [roleGuard('ADMIN')],
        loadComponent: () => import('./features/agent-list').then((m) => m.AgentListComponent),
      },
      { path: 'inquiries', title: 'Consultas', loadComponent: () => import('./features/inquiry-list').then((m) => m.InquiryListComponent) },
      { path: 'inquiries/new', title: 'Nueva consulta', loadComponent: () => import('./features/inquiry-form').then((m) => m.InquiryFormComponent) },
    ],
  },
  { path: '**', redirectTo: '' },
];
