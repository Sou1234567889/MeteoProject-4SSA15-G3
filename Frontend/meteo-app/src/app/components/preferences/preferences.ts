
import {
  Component,
  OnInit,
  inject,
  signal
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  Preferences as PreferencesService,
  PreferenceUtilisateur,
  Favori,
  Ville
} from '../../services/preferences';

import { ProfileService } from '../../services/profile';

@Component({
  selector: 'app-preferences',
  imports: [CommonModule, FormsModule],
  templateUrl: './preferences.html',
  styleUrl: './preferences.css',
})
export class Preferences implements OnInit {

  private service = inject(PreferencesService);
  private profileService = inject(ProfileService);

  idUtilisateur = '';

  preference: PreferenceUtilisateur = {
    idUtilisateur: '',
    langue: 'FR',
    unites: 'CELSIUS'
  };

  favoris = signal<Favori[]>([]);
  villes = signal<Ville[]>([]);

  villeSelectionnee = '';

  chargement = signal(false);
  sauvegarde = signal(false);
  preferenceChargee = signal(false);
  favorisCharges = signal(false);

  messageSucces = signal('');
  messageErreur = signal('');

  ngOnInit(): void {

    const id = this.profileService.getIdUtilisateur();

    if (!id) {
      this.messageErreur.set(
        'Profil utilisateur indisponible.'
      );
      return;
    }

    this.idUtilisateur = String(id);
    this.preference.idUtilisateur = this.idUtilisateur;

    this.chargerPreference();
    this.chargerFavoris();
    this.chargerVilles();
  }

  chargerPreference(): void {

    this.chargement.set(true);
    this.preferenceChargee.set(false);

    this.service
      .getPreference(this.idUtilisateur)
      .subscribe({

        next: (data) => {
          if (data) {
            this.preference = data;
          }

          this.preferenceChargee.set(true);
          this.chargement.set(false);
        },

        error: (err) => {
          this.chargement.set(false);

          if (err.status === 404) {
            this.preferenceChargee.set(true);
            return;
          }

          this.messageErreur.set(
            'Impossible de charger les préférences.'
          );
        }
      });
  }

  chargerFavoris(): void {

    this.favorisCharges.set(false);

    this.service
      .getFavoris(this.idUtilisateur)
      .subscribe({

        next: (data) => {
          this.favoris.set(data ?? []);
          this.favorisCharges.set(true);
        },

        error: () => {
          this.messageErreur.set(
            'Impossible de charger les favoris.'
          );
        }
      });
  }

  chargerVilles(): void {

    this.service.getVilles().subscribe({

      next: (data) => {
        this.villes.set(data);
      },

      error: () => {
        this.messageErreur.set(
          'Impossible de charger les villes.'
        );
      }
    });
  }

  enregistrer(): void {

    if (
      !this.idUtilisateur ||
      !this.preferenceChargee() ||
      this.sauvegarde()
    ) {
      return;
    }

    this.sauvegarde.set(true);
    this.messageErreur.set('');
    this.messageSucces.set('');

    const data: PreferenceUtilisateur = {
      ...this.preference,
      idUtilisateur: this.idUtilisateur
    };

    const requete = data.id
      ? this.service.modifierPreference(data.id, data)
      : this.service.ajouterPreference(data);

    requete.subscribe({

      next: (resultat) => {

        this.preference = resultat;

        this.sauvegarde.set(false);

        this.messageSucces.set(
          'Vos préférences ont été enregistrées.'
        );
      },

      error: () => {

        this.sauvegarde.set(false);

        this.messageErreur.set(
          'Erreur lors de l’enregistrement.'
        );
      }
    });
  }

  ajouterFavori(): void {

    if (
      !this.villeSelectionnee ||
      !this.idUtilisateur ||
      !this.favorisCharges()
    ) {
      return;
    }

    const existe = this.favoris().some(
      f => String(f.idVille) === this.villeSelectionnee
    );

    if (existe) {
      this.messageErreur.set(
        'Cette ville est déjà dans vos favoris.'
      );
      return;
    }

    this.messageErreur.set('');
    this.messageSucces.set('');

    const favori: Favori = {
      idUtilisateur: this.idUtilisateur,
      idVille: this.villeSelectionnee
    };

    this.service.ajouterFavori(favori).subscribe({

      next: () => {

        this.villeSelectionnee = '';

        this.chargerFavoris();

        this.messageSucces.set(
          'Ville ajoutée aux favoris.'
        );
      },

      error: () => {
        this.messageErreur.set(
          'Impossible d’ajouter cette ville.'
        );
      }
    });
  }

  supprimerFavori(favori: Favori): void {

    if (!favori.id) return;

    if (!confirm('Supprimer cette ville des favoris ?')) {
      return;
    }

    this.messageErreur.set('');
    this.messageSucces.set('');

    this.service
      .supprimerFavori(favori.id)
      .subscribe({

        next: () => {

          this.chargerFavoris();

          this.messageSucces.set(
            'Ville supprimée des favoris.'
          );
        },

        error: () => {
          this.messageErreur.set(
            'Impossible de supprimer ce favori.'
          );
        }
      });
  }

  getNomVille(idVille: string): string {

    const ville = this.villes().find(
      v => String(v.id) === String(idVille)
    );

    return ville?.nom ?? `Ville ${idVille}`;
  }

  getRegionVille(idVille: string): string {

    const ville = this.villes().find(
      v => String(v.id) === String(idVille)
    );

    return ville?.regionNom ?? '';
  }

  reinitialiser(): void {

    this.preference = {
      ...this.preference,
      langue: 'FR',
      unites: 'CELSIUS'
    };

    this.messageErreur.set('');

    this.messageSucces.set(
      'Valeurs par défaut restaurées. Cliquez sur Enregistrer.'
    );
  }
}
