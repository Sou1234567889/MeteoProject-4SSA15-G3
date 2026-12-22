import {
  Component,
  OnInit,
  inject,
  signal,
  computed,
  HostListener
} from '@angular/core';

import { FormsModule } from '@angular/forms';

import {
  Meteo as MeteoService
} from '../../services/meteo';

import {
  Localisation as LocalisationService
} from '../../services/localisation';

import {
  DonneesMeteo,
  ConditionMeteo
} from '../../models/meteo.model';

import {
  Ville
} from '../../models/localisation.model';

@Component({
  selector: 'app-meteo',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './meteo.html',
  styleUrl: './meteo.css'
})
export class Meteo implements OnInit {

  private meteoService = inject(MeteoService);

  private localisationService = inject(LocalisationService);

  donnees = signal<DonneesMeteo[]>([]);

  villes = signal<Ville[]>([]);

  chargement = signal(false);
  chargementVilles = signal(false);
  enCours = signal(false);

  erreur = signal('');
  erreurVilles = signal('');
  erreurModal = signal('');
  message = signal('');

  modalOuvert = signal(false);
  modalSuppression = signal(false);

  recherche = '';

  idModification: string | null = null;

  donneeASupprimer: DonneesMeteo | null = null;

  conditions = Object.values(ConditionMeteo);

  formulaire: DonneesMeteo = this.formulaireVide();

  // Statistiques dynamiques

  total = computed(() => this.donnees().length);

  nombreVilles = computed(() =>
    new Set(
      this.donnees().map(d => d.idVille)
    ).size
  );

  temperatureMoyenne = computed(() => {

    const liste = this.donnees();

    if (!liste.length) return '—';

    return (
      liste.reduce(
        (total, d) => total + d.temperature, 0
      ) / liste.length
    ).toFixed(1) + '°C';

  });

  // Initialisation

  ngOnInit(): void {

    this.chargerVilles();
    this.charger();

  }

  // Récupérer les villes depuis Localisation

  chargerVilles(): void {

    this.chargementVilles.set(true);
    this.erreurVilles.set('');

    this.localisationService.getAllVilles().subscribe({

      next: data => {

        this.villes.set(
          [...data].sort(
            (a, b) => a.nom.localeCompare(b.nom)
          )
        );

        this.chargementVilles.set(false);

      },

      error: () => {

        this.erreurVilles.set(
          'Impossible de récupérer la liste des villes.'
        );

        this.chargementVilles.set(false);

      }

    });

  }

  // Nom de la ville

  nomVille(idVille: string): string {

    const ville = this.villes().find(
      v => String(v.id) === idVille
    );

    return ville?.nom ?? `Ville ${idVille}`;

  }

  // Nom de la région

  nomRegion(idVille: string): string {

    const ville = this.villes().find(
      v => String(v.id) === idVille
    );

    return ville?.regionNom ?? '—';

  }

  // Vérifier si la ville existe

  villeExiste(idVille: string): boolean {

    return this.villes().some(
      v => String(v.id) === idVille
    );

  }

  // Formulaire vide

  formulaireVide(): DonneesMeteo {

    return {
      idVille: '',
      temperature: 0,
      humidite: 0,
      vitesseVent: 0,
      condition: ConditionMeteo.ENSOLEILLE,
      qualiteAir: 0,
      uvIndex: 0
    };

  }

  // Récupérer les données météo

  charger(): void {

    if (this.chargement()) return;

    this.chargement.set(true);
    this.erreur.set('');

    const ville = this.recherche.trim();

    const requete = ville

      ? this.meteoService.getMeteoByVille(ville)

      : this.meteoService.getAllMeteo();

    requete.subscribe({

      next: data => {

        this.donnees.set(data);
        this.chargement.set(false);

      },

      error: () => {

        this.donnees.set([]);

        this.erreur.set(
          'Impossible de charger les données météorologiques.'
        );

        this.chargement.set(false);

      }

    });

  }

  // Recherche automatique sans bouton

  changerVille(idVille: string): void {

    this.recherche = idVille;

    this.message.set('');

    this.charger();

  }

  // Popup ajout

  ouvrirAjout(): void {

    this.idModification = null;

    this.formulaire = this.formulaireVide();

    // Présélectionner la ville recherchée

    if (this.villeExiste(this.recherche)) {
      this.formulaire.idVille = this.recherche;
    }

    this.erreurModal.set('');
    this.message.set('');

    this.modalOuvert.set(true);

  }

  // Popup modification

  modifier(data: DonneesMeteo): void {

    if (!data.id) return;

    this.idModification = data.id;

    this.formulaire = { ...data };

    this.erreurModal.set('');
    this.message.set('');

    this.modalOuvert.set(true);

  }

  // Fermer le popup

  fermerModal(): void {

    if (this.enCours()) return;

    this.modalOuvert.set(false);

    this.idModification = null;

    this.erreurModal.set('');

  }

  // Ajouter ou modifier une donnée

  enregistrer(): void {

    if (this.enCours()) return;

    this.erreurModal.set('');

    const data = {

      ...this.formulaire,

      idVille: this.formulaire.idVille.trim()

    };

    // Validation de la ville

    if (!this.villeExiste(data.idVille)) {

      this.erreurModal.set(
        'Veuillez sélectionner une ville valide.'
      );

      return;

    }

    // Validation des valeurs

    const valeurs = [

      data.temperature,
      data.humidite,
      data.vitesseVent,
      data.qualiteAir,
      data.uvIndex

    ];

    if (
      valeurs.some(v => !Number.isFinite(v)) ||
      data.humidite < 0 ||
      data.humidite > 100 ||
      data.vitesseVent < 0 ||
      data.qualiteAir < 0 ||
      data.uvIndex < 0
    ) {

      this.erreurModal.set(
        'Veuillez vérifier les valeurs météorologiques.'
      );

      return;

    }

    this.enCours.set(true);

    const modification = this.idModification !== null;

    const requete = this.idModification

      ? this.meteoService.updateMeteo(
          this.idModification,
          data
        )

      : this.meteoService.addMeteo(data);

    requete.subscribe({

      next: () => {

        this.enCours.set(false);

        this.fermerModal();

        this.message.set(
          modification
            ? 'Donnée modifiée avec succès.'
            : 'Donnée ajoutée avec succès.'
        );

        // Afficher la ville enregistrée

        this.recherche = data.idVille;

        this.charger();

      },

      error: () => {

        this.erreurModal.set(
          'Impossible d’enregistrer cette donnée.'
        );

        this.enCours.set(false);

      }

    });

  }

  // Popup suppression

  ouvrirSuppression(data: DonneesMeteo): void {

    if (!data.id) return;

    this.donneeASupprimer = data;

    this.erreurModal.set('');
    this.message.set('');

    this.modalSuppression.set(true);

  }

  // Annuler la suppression

  fermerSuppression(): void {

    if (this.enCours()) return;

    this.modalSuppression.set(false);

    this.donneeASupprimer = null;

    this.erreurModal.set('');

  }

  // Supprimer définitivement

  confirmerSuppression(): void {

    const id = this.donneeASupprimer?.id;

    if (!id || this.enCours()) return;

    this.enCours.set(true);
    this.erreurModal.set('');

    this.meteoService.deleteMeteo(id).subscribe({

      next: () => {

        this.enCours.set(false);

        this.fermerSuppression();

        this.message.set(
          'Donnée supprimée avec succès.'
        );

        this.charger();

      },

      error: () => {

        this.erreurModal.set(
          'Impossible de supprimer cette donnée.'
        );

        this.enCours.set(false);

      }

    });

  }

  // Libellés des conditions

  formatCondition(condition: string): string {

    const labels: Record<string, string> = {

      ENSOLEILLE: 'Ensoleillé',
      NUAGEUX: 'Nuageux',
      PLUVIEUX: 'Pluvieux',
      ORAGEUX: 'Orageux',
      NEIGEUX: 'Neigeux',
      VENTEUX: 'Venteux'

    };

    return labels[condition] || condition;

  }

  // Images météo

  imageCondition(condition: string): string {

    const images: Record<string, string> = {

      ENSOLEILLE: 'ensoleille.png',
      NUAGEUX: 'nuageux.png',
      PLUVIEUX: 'pluvieux.png',
      ORAGEUX: 'orageux.png',
      NEIGEUX: 'neigeux.png',
      VENTEUX: 'couvert.png'

    };

    return 'images/weather/' +
      (images[condition] || 'couvert.png');

  }

  // Fermer les popups avec Echap

  @HostListener('document:keydown.escape')
  fermerAvecEscape(): void {

    if (this.modalOuvert()) {
      this.fermerModal();
    }

    if (this.modalSuppression()) {
      this.fermerSuppression();
    }

  }

}