import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  StatistiqueVille,
  StatistiqueVilleRequest,
  RapportStatistique,
  RapportRequest,
  TendanceResponse
} from '../models/statistiques.model';

@Injectable({
  providedIn: 'root'
})
export class Statistiques {

  private http = inject(HttpClient);

  private apiUrl = '/api/statistiques';

  // ==========================
  // STATISTIQUES VILLES
  // ==========================

  getAllStatistiques(): Observable<StatistiqueVille[]> {
    return this.http.get<StatistiqueVille[]>(
      `${this.apiUrl}/villes`
    );
  }

  getStatistiquesByVille(
    idVille: string
  ): Observable<StatistiqueVille[]> {
    return this.http.get<StatistiqueVille[]>(
      `${this.apiUrl}/villes/${idVille}`
    );
  }

  ajouterStatistique(
    data: StatistiqueVilleRequest
  ): Observable<StatistiqueVille> {
    return this.http.post<StatistiqueVille>(
      `${this.apiUrl}/villes`, data
    );
  }

  modifierStatistique(
    id: string,
    data: StatistiqueVilleRequest
  ): Observable<StatistiqueVille> {
    return this.http.put<StatistiqueVille>(
      `${this.apiUrl}/villes/${id}`, data
    );
  }

  supprimerStatistique(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/villes/${id}`
    );
  }

  // ==========================
  // RAPPORTS STATISTIQUES
  // ==========================

  getAllRapports(): Observable<RapportStatistique[]> {
    return this.http.get<RapportStatistique[]>(
      `${this.apiUrl}/rapports`
    );
  }

  getRapportById(id: string): Observable<RapportStatistique> {
    return this.http.get<RapportStatistique>(
      `${this.apiUrl}/rapports/${id}`
    );
  }

  genererRapport(
    data: RapportRequest
  ): Observable<RapportStatistique> {
    return this.http.post<RapportStatistique>(
      `${this.apiUrl}/rapports`, data
    );
  }

  modifierRapport(
    id: string,
    data: RapportRequest
  ): Observable<RapportStatistique> {
    return this.http.put<RapportStatistique>(
      `${this.apiUrl}/rapports/${id}`, data
    );
  }

  supprimerRapport(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/rapports/${id}`
    );
  }

  // ==========================
  // TENDANCES METEO
  // ==========================

  getTendancesByVille(
    idVille: string
  ): Observable<TendanceResponse> {
    return this.http.get<TendanceResponse>(
      `${this.apiUrl}/tendances/${idVille}`
    );
  }
}