
import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

export interface UtilisateurProfile {
  id: number;
  nomUtilisateur: string;
  email: string;
  dateCreation: string;
  roles: string[];
}

@Injectable({
  providedIn: 'root'
})
export class ProfileService {

  private readonly http = inject(HttpClient);

  readonly profil = signal<UtilisateurProfile | null>(null);

  readonly erreur = signal<string | null>(null);

  async synchroniser(): Promise<void> {

    this.erreur.set(null);

    try {

      const utilisateur = await firstValueFrom(
        this.http.post<UtilisateurProfile>(
          '/api/utilisateurs/me',
          {}
        )
      );

      this.profil.set(utilisateur);

    } catch (error) {

      this.profil.set(null);

      this.erreur.set(
        'Impossible de synchroniser le profil utilisateur'
      );

      console.error('Erreur synchronisation profil', error);

    }
  }

  getIdUtilisateur(): number | null {
    return this.profil()?.id ?? null;
  }
}
