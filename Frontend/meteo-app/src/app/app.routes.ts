
import { Routes } from '@angular/router';

import { Dashboard } from './components/dashboard/dashboard';
import { AdminDashboard } from './components/admin-dashboard/admin-dashboard';

import { Meteo } from './components/meteo/meteo';
import { Localisation } from './components/localisation/localisation';
import { Previsions } from './components/previsions/previsions';
import { Historique } from './components/historique/historique';
import { Alertes } from './components/alertes/alertes';
import { Preferences } from './components/preferences/preferences';
import { Abonnements } from './components/abonnements/abonnements';
import { Statistiques } from './components/statistiques/statistiques';
import { Notifications } from './components/notifications/notifications';
import { Login } from './components/login/login';
import { Register } from './components/register/register';
import { NotFound } from './components/not-found/not-found';

import { authGuard } from './guards/auth-guard';
import { roleGuard } from './guards/role-guard';
import { dashboardGuard } from './guards/dashboard-guard';

export const routes: Routes = [

  // Page d'accueil
  {
    path: '',
    redirectTo: 'dashboard',
    pathMatch: 'full'
  },

  // Pages publiques
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  {
    path: 'signup',
    redirectTo: 'register',
    pathMatch: 'full'
  },

  // Redirection automatique selon le rôle
  {
    path: 'dashboard',
    component: Dashboard,
    canActivate: [dashboardGuard]
  },

  // Dashboard ADMIN
  {
    path: 'admin/dashboard',
    component: AdminDashboard,
    canActivate: [authGuard, roleGuard],
    data: { role: 'ADMIN' }
  },

  // Dashboard USER
  {
    path: 'user/dashboard',
    component: Dashboard,
    canActivate: [authGuard, roleGuard],
    data: { role: 'USER' }
  },

  // Microservices
  {
    path: 'meteo',
    component: Meteo,
    canActivate: [authGuard]
  },
  {
    path: 'localisation',
    component: Localisation,
    canActivate: [authGuard]
  },
  {
    path: 'previsions',
    component: Previsions,
    canActivate: [authGuard]
  },
  {
    path: 'historique',
    component: Historique,
    canActivate: [authGuard]
  },
  {
    path: 'alertes',
    component: Alertes,
    canActivate: [authGuard]
  },
  {
    path: 'preferences',
    component: Preferences,
    canActivate: [authGuard]
  },
  {
    path: 'abonnements',
    component: Abonnements,
    canActivate: [authGuard]
  },
  {
    path: 'statistiques',
    component: Statistiques,
    canActivate: [authGuard]
  },
  {
    path: 'notifications',
    component: Notifications,
    canActivate: [authGuard]
  },

  // Page introuvable
  { path: '**', component: NotFound }
];
