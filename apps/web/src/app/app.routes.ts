import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login.page').then((m) => m.LoginPage) },
  {
    path: '',
    loadComponent: () => import('./layout/shell.component').then((m) => m.ShellComponent),
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', loadComponent: () => import('./pages/dashboard.page').then((m) => m.DashboardPage) },
      { path: 'participants', loadComponent: () => import('./pages/participants.page').then((m) => m.ParticipantsPage) },
      { path: 'participants/:id', loadComponent: () => import('./pages/participant-detail.page').then((m) => m.ParticipantDetailPage) },
      { path: 'queue', loadComponent: () => import('./pages/queue.page').then((m) => m.QueuePage) },
      { path: 'knowledge', loadComponent: () => import('./pages/knowledge.page').then((m) => m.KnowledgePage) },
      { path: 'rag', loadComponent: () => import('./pages/rag.page').then((m) => m.RagPage) },
      { path: 'imports', loadComponent: () => import('./pages/imports.page').then((m) => m.ImportsPage) },
      { path: 'models', loadComponent: () => import('./pages/models.page').then((m) => m.ModelsPage) },
      { path: 'research', loadComponent: () => import('./pages/research.page').then((m) => m.ResearchPage) },
      { path: 'audit', loadComponent: () => import('./pages/audit.page').then((m) => m.AuditPage) },
    ],
  },
];
