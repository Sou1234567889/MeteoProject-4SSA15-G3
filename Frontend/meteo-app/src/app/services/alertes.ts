import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Alerte,
  TypeAlerte,
  SeuilAlerte,
  Severite
} from '../models/alertes.model';

@Injectable({
  providedIn: 'root'
})
export class Alertes {

  private http = inject(HttpClient);
  private api = '/api';

  // ==========================
  // CRUD ALERTES
  // ==========================

  getAllAlertes(): Observable<Alerte[]> {
    return this.http.get<Alerte[]>(
      `${this.api}/alertes`
    );
  }

  getAlerteById(id: number): Observable<Alerte> {
    return this.http.get<Alerte>(
      `${this.api}/alertes/${id}`
    );
  }

  getAlertesByVille(idVille: number): Observable<Alerte[]> {
    return this.http.get<Alerte[]>(
      `${this.api}/alertes/ville/${idVille}`
    );
  }

  addAlerte(data: Alerte): Observable<Alerte> {
    return this.http.post<Alerte>(
      `${this.api}/alertes`, data
    );
  }

  updateAlerte(id: number, data: Alerte): Observable<Alerte> {
    return this.http.put<Alerte>(
      `${this.api}/alertes/${id}`, data
    );
  }

  deleteAlerte(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.api}/alertes/${id}`
    );
  }

  // ==========================
  // CRUD TYPES D'ALERTES
  // ==========================

  getAllTypesAlertes(): Observable<TypeAlerte[]> {
    return this.http.get<TypeAlerte[]>(
      `${this.api}/types-alertes`
    );
  }

  getTypeAlerteById(id: number): Observable<TypeAlerte> {
    return this.http.get<TypeAlerte>(
      `${this.api}/types-alertes/${id}`
    );
  }

  addTypeAlerte(data: TypeAlerte): Observable<TypeAlerte> {
    return this.http.post<TypeAlerte>(
      `${this.api}/types-alertes`, data
    );
  }

  updateTypeAlerte(
    id: number,
    data: TypeAlerte
  ): Observable<TypeAlerte> {
    return this.http.put<TypeAlerte>(
      `${this.api}/types-alertes/${id}`, data
    );
  }

  deleteTypeAlerte(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.api}/types-alertes/${id}`
    );
  }

  // ==========================
  // CRUD SEUILS D'ALERTES
  // ==========================

  getAllSeuilsAlertes(): Observable<SeuilAlerte[]> {
    return this.http.get<SeuilAlerte[]>(
      `${this.api}/seuils-alertes`
    );
  }

  getSeuilAlerteById(id: number): Observable<SeuilAlerte> {
    return this.http.get<SeuilAlerte>(
      `${this.api}/seuils-alertes/${id}`
    );
  }

  getSeuilsByType(idType: number): Observable<SeuilAlerte[]> {
    return this.http.get<SeuilAlerte[]>(
      `${this.api}/seuils-alertes/type/${idType}`
    );
  }

  addSeuilAlerte(data: SeuilAlerte): Observable<SeuilAlerte> {
    return this.http.post<SeuilAlerte>(
      `${this.api}/seuils-alertes`, data
    );
  }

  updateSeuilAlerte(
    id: number,
    data: SeuilAlerte
  ): Observable<SeuilAlerte> {
    return this.http.put<SeuilAlerte>(
      `${this.api}/seuils-alertes/${id}`, data
    );
  }

  deleteSeuilAlerte(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.api}/seuils-alertes/${id}`
    );
  }
}