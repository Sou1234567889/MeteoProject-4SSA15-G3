import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  DonneesMeteo,
  Prevision,
  HistoriqueMeteo
} from '../models/meteo.model';

@Injectable({
  providedIn: 'root'
})
export class Meteo {

  private http = inject(HttpClient);

  private api = '/api';

  // Données météorologiques

  getAllMeteo(): Observable<DonneesMeteo[]> {
    return this.http.get<DonneesMeteo[]>(
      `${this.api}/meteo`
    );
  }

  getMeteoById(id: string): Observable<DonneesMeteo> {
    return this.http.get<DonneesMeteo>(
      `${this.api}/meteo/${id}`
    );
  }

  getMeteoByVille(idVille: string): Observable<DonneesMeteo[]> {
    return this.http.get<DonneesMeteo[]>(
      `${this.api}/meteo/ville/${encodeURIComponent(idVille)}`
    );
  }

  addMeteo(data: DonneesMeteo): Observable<DonneesMeteo> {
    return this.http.post<DonneesMeteo>(
      `${this.api}/meteo`, data
    );
  }

  updateMeteo(id: string, data: DonneesMeteo): Observable<DonneesMeteo> {
    return this.http.put<DonneesMeteo>(
      `${this.api}/meteo/${id}`, data
    );
  }

  deleteMeteo(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.api}/meteo/${id}`
    );
  }

 // Prévisions

getAllPrevisions(): Observable<Prevision[]> {
  return this.http.get<Prevision[]>(
    `${this.api}/previsions`
  );
}

getPrevisionById(id: string): Observable<Prevision> {
  return this.http.get<Prevision>(
    `${this.api}/previsions/${id}`
  );
}

getPrevisionsByVille(idVille: string): Observable<Prevision[]> {
  return this.http.get<Prevision[]>(
    `${this.api}/previsions/ville/${encodeURIComponent(idVille)}`
  );
}

addPrevision(data: Prevision): Observable<Prevision> {
  return this.http.post<Prevision>(
    `${this.api}/previsions`, data
  );
}

updatePrevision(id: string, data: Prevision): Observable<Prevision> {
  return this.http.put<Prevision>(
    `${this.api}/previsions/${id}`, data
  );
}

deletePrevision(id: string): Observable<void> {
  return this.http.delete<void>(
    `${this.api}/previsions/${id}`
  );
}

// Historique

getAllHistoriques(): Observable<HistoriqueMeteo[]> {
  return this.http.get<HistoriqueMeteo[]>(
    `${this.api}/historiques`
  );
}

getHistoriqueById(id: string): Observable<HistoriqueMeteo> {
  return this.http.get<HistoriqueMeteo>(
    `${this.api}/historiques/${id}`
  );
}

getHistoriquesByVille(idVille: string): Observable<HistoriqueMeteo[]> {
  return this.http.get<HistoriqueMeteo[]>(
    `${this.api}/historiques/ville/${encodeURIComponent(idVille)}`
  );
}

addHistorique(data: HistoriqueMeteo): Observable<HistoriqueMeteo> {
  return this.http.post<HistoriqueMeteo>(
    `${this.api}/historiques`, data
  );
}

updateHistorique(id: string, data: HistoriqueMeteo): Observable<HistoriqueMeteo> {
  return this.http.put<HistoriqueMeteo>(
    `${this.api}/historiques/${id}`, data
  );
}

deleteHistorique(id: string): Observable<void> {
  return this.http.delete<void>(
    `${this.api}/historiques/${id}`
  );
}
}