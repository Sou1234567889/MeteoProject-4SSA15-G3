import { Routes } from '@angular/router';

import { Dashboard } from './components/dashboard/dashboard';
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

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'dashboard', component: Dashboard },
  { path: 'meteo', component: Meteo },
  { path: 'localisation', component: Localisation },
  { path: 'previsions', component: Previsions },
  { path: 'historique', component: Historique },
  { path: 'alertes', component: Alertes },
  { path: 'preferences', component: Preferences },
  { path: 'abonnements', component: Abonnements },
  { path: 'statistiques', component: Statistiques },
  { path: 'notifications', component: Notifications },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: '**', component: NotFound }
];