
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface PreferenceUtilisateur {
  id?: string;
  idUtilisateur: string;
  langue: string;
  unites: string;
}

export interface Favori {
  id?: string;
  idUtilisateur: string;
  idVille: string;
}

export interface Ville {
  id: number;
  nom: string;
  regionNom: string;
}

@Injectable({
  providedIn: 'root'
})
export class Preferences {
  private http = inject(HttpClient);

  private api = '/api/preferences';
  private apiFavoris = '/api/favoris';

  getPreference(idUtilisateur: string) {
    return this.http.get<PreferenceUtilisateur>(
      `${this.api}/utilisateur/${idUtilisateur}`
    );
  }

  ajouterPreference(preference: PreferenceUtilisateur) {
    return this.http.post<PreferenceUtilisateur>(
      this.api,
      preference
    );
  }

  modifierPreference(
    id: string,
    preference: PreferenceUtilisateur
  ) {
    return this.http.put<PreferenceUtilisateur>(
      `${this.api}/${id}`,
      preference
    );
  }

  getFavoris(idUtilisateur: string) {
    return this.http.get<Favori[]>(
      `${this.apiFavoris}/utilisateur/${idUtilisateur}`
    );
  }

  ajouterFavori(favori: Favori) {
    return this.http.post<Favori>(
      this.apiFavoris,
      favori
    );
  }

  supprimerFavori(id: string) {
    return this.http.delete<void>(
      `${this.apiFavoris}/${id}`
    );
  }

  getVilles() {
    return this.http.get<Ville[]>('/api/villes');
  }
}
