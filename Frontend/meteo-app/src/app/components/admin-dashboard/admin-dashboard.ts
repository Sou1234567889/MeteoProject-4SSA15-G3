
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-admin-dashboard',
  imports: [RouterLink],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboard {

  private readonly authService = inject(AuthService);

  get username(): string {
    return this.authService.getUsername();
  }

  modules = [
    {
      titre: 'Gestion météorologique',
      description: 'Ajouter, modifier et consulter les données météorologiques.',
      route: '/meteo'
    },
    {
      titre: 'Gestion des localisations',
      description: 'Administrer les pays, les régions et les villes.',
      route: '/localisation'
    },
    {
      titre: 'Gestion des prévisions',
      description: 'Gérer les prévisions météorologiques.',
      route: '/previsions'
    },
    {
      titre: 'Gestion des historiques',
      description: 'Consulter et gérer les historiques météorologiques.',
      route: '/historique'
    },
    {
      titre: 'Gestion des alertes',
      description: 'Gérer les alertes, les types et les seuils.',
      route: '/alertes'
    },
    {
      titre: 'Gestion des statistiques',
      description: 'Consulter les statistiques et générer des rapports.',
      route: '/statistiques'
    },
    {
      titre: 'Gestion des abonnements',
      description: 'Administrer les abonnements aux alertes météo.',
      route: '/abonnements'
    },
    {
      titre: 'Gestion des préférences',
      description: 'Consulter et gérer les préférences des utilisateurs.',
      route: '/preferences'
    },
    {
      titre: 'Gestion des notifications',
      description: 'Administrer les notifications, les canaux et les modèles.',
      route: '/notifications'
    }
  ];
}
