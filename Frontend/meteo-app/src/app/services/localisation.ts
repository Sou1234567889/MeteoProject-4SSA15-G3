import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Continent,
  Pays,
  PaysRequest,
  Region,
  RegionRequest,
  Ville,
  VilleMeteo,
  VilleRequest
} from '../models/localisation.model';

@Injectable({
  providedIn: 'root'
})
export class Localisation {

  private http = inject(HttpClient);
  private api = '/api';

  // =========================
  // PAYS
  // =========================

  getAllPays(continent?: Continent): Observable<Pays[]> {

    let params = new HttpParams();

    if (continent) {
      params = params.set('continent', continent);
    }

    return this.http.get<Pays[]>(
      `${this.api}/pays`, { params }
    );
  }

  getPaysById(id: number): Observable<Pays> {

    return this.http.get<Pays>(
      `${this.api}/pays/${id}`
    );
  }

  addPays(data: PaysRequest): Observable<Pays> {

    return this.http.post<Pays>(
      `${this.api}/pays`, data
    );
  }

  updatePays(id: number, data: PaysRequest): Observable<Pays> {

    return this.http.put<Pays>(
      `${this.api}/pays/${id}`, data
    );
  }

  deletePays(id: number): Observable<void> {

    return this.http.delete<void>(
      `${this.api}/pays/${id}`
    );
  }

  // =========================
  // REGIONS
  // =========================

  getAllRegions(paysId?: number): Observable<Region[]> {

    let params = new HttpParams();

    if (paysId !== undefined) {
      params = params.set('paysId', paysId);
    }

    return this.http.get<Region[]>(
      `${this.api}/regions`, { params }
    );
  }

  getRegionById(id: number): Observable<Region> {

    return this.http.get<Region>(
      `${this.api}/regions/${id}`
    );
  }

  addRegion(data: RegionRequest): Observable<Region> {

    return this.http.post<Region>(
      `${this.api}/regions`, data
    );
  }

  updateRegion(
    id: number,
    data: RegionRequest
  ): Observable<Region> {

    return this.http.put<Region>(
      `${this.api}/regions/${id}`, data
    );
  }

  deleteRegion(id: number): Observable<void> {

    return this.http.delete<void>(
      `${this.api}/regions/${id}`
    );
  }

  // =========================
  // VILLES
  // =========================

  getAllVilles(
    regionId?: number,
    nom?: string
  ): Observable<Ville[]> {

    let params = new HttpParams();

    if (regionId !== undefined) {
      params = params.set('regionId', regionId);
    }

    if (nom?.trim()) {
      params = params.set('nom', nom.trim());
    }

    return this.http.get<Ville[]>(
      `${this.api}/villes`, { params }
    );
  }

  getVilleById(id: number): Observable<Ville> {

    return this.http.get<Ville>(
      `${this.api}/villes/${id}`
    );
  }

  // Ville avec sa meteo actuelle (OpenFeign vers MeteoService)

  getVilleMeteo(id: number): Observable<VilleMeteo> {

    return this.http.get<VilleMeteo>(
      `${this.api}/villes/${id}/meteo`
    );
  }

  addVille(data: VilleRequest): Observable<Ville> {

    return this.http.post<Ville>(
      `${this.api}/villes`, data
    );
  }

  updateVille(
    id: number,
    data: VilleRequest
  ): Observable<Ville> {

    return this.http.put<Ville>(
      `${this.api}/villes/${id}`, data
    );
  }

  deleteVille(id: number): Observable<void> {

    return this.http.delete<void>(
      `${this.api}/villes/${id}`
    );
  }

}