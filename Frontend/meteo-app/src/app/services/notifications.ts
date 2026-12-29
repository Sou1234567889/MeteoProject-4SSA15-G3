
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Notification {
  id: number;
  idUtilisateur: number;
  message: string;
  type: 'EMAIL' | 'SMS' | 'PUSH';
  statut: 'EN_ATTENTE' | 'ENVOYEE' | 'ECHOUEE' | 'LUE';
  dateEnvoi: string | null;
  canalNotificationId: number;
  canalNom: string;
}

export interface PagedNotifications {
  items: Notification[];
  page: number;
  pageSize: number;
  totalCount: number;
  totalPages: number;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = '/api/notifications';

  getNotifications(
    idUtilisateur: number,
    page = 1
  ): Observable<PagedNotifications> {

    return this.http.get<PagedNotifications>(
      this.apiUrl,
      {
        params: {
          idUtilisateur,
          page,
          pageSize: 20
        }
      }
    );
  }

  marquerCommeLue(id: number): Observable<Notification> {

    return this.http.post<Notification>(
      `${this.apiUrl}/${id}/lire`,
      {}
    );
  }
}
