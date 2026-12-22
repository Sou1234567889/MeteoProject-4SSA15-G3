import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import {
  AbonnementAlerte,
  AbonnementRequest,
  EurekaInstance,
  StatutAbonnement
} from '../models/abonnements.model';

@Injectable({
  providedIn: 'root',
})
export class Abonnements {

  private http = inject(HttpClient);

  // Toutes les requetes /api passent par l'API Gateway (proxy -> :8085),
  // qui retrouve le microservice ABONNEMENT via Eureka (lb://ABONNEMENT).
  private api = '/api/abonnements';

  getAll(): Observable<AbonnementAlerte[]> {
    return this.http.get<AbonnementAlerte[]>(this.api);
  }

  getByUtilisateur(idUtilisateur: number): Observable<AbonnementAlerte[]> {
    return this.http.get<AbonnementAlerte[]>(`${this.api}/utilisateurs/${idUtilisateur}`);
  }

  create(req: AbonnementRequest): Observable<AbonnementAlerte> {
    return this.http.post<AbonnementAlerte>(this.api, req);
  }

  updateStatut(id: number, statut: StatutAbonnement): Observable<AbonnementAlerte> {
    return this.http.put<AbonnementAlerte>(`${this.api}/${id}/statut`, { statut });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/${id}`);
  }

  // =========================
  // TEST DE CONNEXION
  // =========================

  /** Liste des services enregistres dans Eureka (proxy /eureka -> :8761). */
  getEurekaInstances(): Observable<EurekaInstance[]> {
    const headers = new HttpHeaders({ Accept: 'application/json' });
    return this.http.get<any>('/eureka/apps', { headers }).pipe(
      map(res => {
        const apps = res?.applications?.application ?? [];
        return apps.flatMap((a: any) =>
          (Array.isArray(a.instance) ? a.instance : [a.instance]).map((i: any) => ({
            app: a.name,
            status: i.status,
            hostName: i.hostName,
            port: i.port?.$ ?? i.port
          }))
        );
      })
    );
  }
}
