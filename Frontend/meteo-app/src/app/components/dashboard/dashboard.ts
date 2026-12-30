import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { forkJoin } from 'rxjs';

import { Meteo } from '../../services/meteo';

import {
  DonneesMeteo,
  Prevision
} from '../../models/meteo.model';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  private meteoService = inject(Meteo);

  meteo = signal<DonneesMeteo | null>(null);
  previsions = signal<Prevision[]>([]);
  chargement = signal(true);
  erreur = signal('');

  idVille = '1';

  ngOnInit(): void {
    this.chargerDashboard();
  }

  chargerDashboard(): void {

    this.chargement.set(true);
    this.erreur.set('');

    forkJoin({
      meteo: this.meteoService.getMeteoByVille(this.idVille),
      previsions: this.meteoService.getPrevisionsByVille(this.idVille)
    }).subscribe({

      next: (data) => {

        this.meteo.set(
          data.meteo.length > 0
            ? data.meteo[0]
            : null
        );

        this.previsions.set(
          [...data.previsions]
            .sort((a, b) => a.date.localeCompare(b.date))
            .slice(0, 7)
        );

        this.chargement.set(false);
      },

      error: () => {

        this.erreur.set(
          'Impossible de récupérer les données météorologiques.'
        );

        this.chargement.set(false);
      }
    });
  }

  formatCondition(condition: string): string {

    const conditions: Record<string, string> = {
      ENSOLEILLE: 'Ensoleillé',
      NUAGEUX: 'Nuageux',
      PLUVIEUX: 'Pluvieux',
      ORAGEUX: 'Orageux',
      NEIGEUX: 'Neigeux',
      VENTEUX: 'Venteux'
    };

    return conditions[condition] || condition;
  }

  hauteurBarre(temperature: number): number {
    return Math.max(5, Math.min(160, (temperature + 30) * 2));
  }
}