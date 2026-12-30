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
  Prevision,
  ConditionMeteo
} from '../../models/meteo.model';

import {
  Ville
} from '../../models/localisation.model';

@Component({
  selector: 'app-previsions',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './previsions.html',
  styleUrl: './previsions.css'
})
export class Previsions implements OnInit {

  private meteoService = inject(MeteoService);

  private localisationService = inject(LocalisationService);

  // Données

  donnees = signal<Prevision[]>([]);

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

  rechercheVille = signal('');
  rechercheDate = signal('');

  idModification: string | null = null;

  previsionASupprimer: Prevision | null = null;

  conditions = Object.values(ConditionMeteo);

  formulaire: Prevision = this.formulaireVide();

  // Filtrage automatique

  previsions = computed(() => {

    let liste = this.donnees();

    const ville = this.rechercheVille();
    const date = this.rechercheDate();

    if (ville) {

      liste = liste.filter(
        p => p.idVille === ville
      );

    }

    if (date) {

      liste = liste.filter(
        p => p.date === date
      );

    }

    return [...liste].sort(
      (a, b) => a.date.localeCompare(b.date)
    );

  });

  // Statistiques dynamiques

  total = computed(() => this.previsions().length);

  temperatureMax = computed(() => {

    const liste = this.previsions();

    return liste.length

      ? Math.max(
          ...liste.map(p => p.tempMax)
        ) + '°C'

      : '—';

  });

  temperatureMin = computed(() => {

    const liste = this.previsions();

    return liste.length

      ? Math.min(
          ...liste.map(p => p.tempMin)
        ) + '°C'

      : '—';

  });

  pluieMoyenne = computed(() => {

    const liste = this.previsions();

    if (!liste.length) return '—';

    return (
      liste.reduce(
        (somme, p) => somme + p.probabilitePluie,
        0
      ) / liste.length
    ).toFixed(0) + ' %';

  });

  // Graphique : une seule ville

  graphique = computed(() => {

    const liste = this.previsions();

    if (
      new Set(
        liste.map(p => p.idVille)
      ).size !== 1
    ) {

      return [];

    }

    return liste.slice(0, 14);

  });

  hauteurBarre(temperature: number): number {

    const valeurs = this.graphique().flatMap(
      p => [p.tempMin, p.tempMax]
    );

    const min = Math.min(0, ...valeurs);
    const max = Math.max(1, ...valeurs);

    return 8 +
      ((temperature - min) / (max - min)) * 140;

  }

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

  // Vérifier la ville

  villeExiste(idVille: string): boolean {

    return this.villes().some(
      v => String(v.id) === idVille
    );

  }

  // Formulaire vide

  formulaireVide(): Prevision {

    const maintenant = new Date();

    const date =
      maintenant.getFullYear() + '-' +
      String(
        maintenant.getMonth() + 1
      ).padStart(2, '0') + '-' +
      String(
        maintenant.getDate()
      ).padStart(2, '0');

    return {

      idVille: '',
      date: date,
      tempMin: 0,
      tempMax: 0,
      condition: ConditionMeteo.ENSOLEILLE,
      probabilitePluie: 0

    };

  }

  // Charger toutes les prévisions

  charger(): void {

    if (this.chargement()) return;

    this.chargement.set(true);
    this.erreur.set('');

    this.meteoService.getAllPrevisions().subscribe({

      next: data => {

        this.donnees.set(data);

        this.chargement.set(false);

      },

      error: () => {

        this.donnees.set([]);

        this.erreur.set(
          'Impossible de charger les prévisions.'
        );

        this.chargement.set(false);

      }

    });

  }

  // Recherche automatique par ville

  changerVille(idVille: string): void {

    this.rechercheVille.set(idVille);

    this.message.set('');

  }

  // Recherche automatique par date

  changerDate(date: string): void {

    this.rechercheDate.set(date);

    this.message.set('');

  }

  // Supprimer uniquement le filtre date

  effacerDate(): void {

    this.rechercheDate.set('');

  }

  // Ajouter une prévision

  ouvrirAjout(): void {

    this.idModification = null;

    this.formulaire = this.formulaireVide();

    if (
      this.villeExiste(this.rechercheVille())
    ) {

      this.formulaire.idVille =
        this.rechercheVille();

    }

    if (this.rechercheDate()) {

      this.formulaire.date =
        this.rechercheDate();

    }

    this.erreurModal.set('');
    this.message.set('');

    this.modalOuvert.set(true);

  }

  // Modifier une prévision

  modifier(prevision: Prevision): void {

    if (!prevision.id) return;

    this.idModification = prevision.id;

    this.formulaire = { ...prevision };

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

  // Enregistrer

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

    // Validation de la date

    if (!data.date) {

      this.erreurModal.set(
        'Veuillez sélectionner une date.'
      );

      return;

    }

    // Validation numérique

    if (
      !Number.isFinite(data.tempMin) ||
      !Number.isFinite(data.tempMax) ||
      !Number.isFinite(data.probabilitePluie)
    ) {

      this.erreurModal.set(
        'Veuillez saisir des valeurs numériques valides.'
      );

      return;

    }

    // Vérifier les températures

    if (data.tempMin > data.tempMax) {

      this.erreurModal.set(
        'La température minimale doit être inférieure ou égale à la température maximale.'
      );

      return;

    }

    // Vérifier la probabilité de pluie

    if (
      data.probabilitePluie < 0 ||
      data.probabilitePluie > 100
    ) {

      this.erreurModal.set(
        'La probabilité de pluie doit être comprise entre 0 et 100 %.'
      );

      return;

    }

    this.enCours.set(true);

    const modification =
      this.idModification !== null;

    const requete = this.idModification

      ? this.meteoService.updatePrevision(
          this.idModification,
          data
        )

      : this.meteoService.addPrevision(data);

    requete.subscribe({

      next: () => {

        this.enCours.set(false);

        this.fermerModal();

        this.message.set(

          modification

            ? 'Prévision modifiée avec succès.'

            : 'Prévision ajoutée avec succès.'

        );

        // Afficher les prévisions de la ville

        this.rechercheVille.set(data.idVille);

        this.rechercheDate.set('');

        this.charger();

      },

      error: () => {

        this.erreurModal.set(
          'Impossible d’enregistrer la prévision.'
        );

        this.enCours.set(false);

      }

    });

  }

  // Popup suppression

  ouvrirSuppression(prevision: Prevision): void {

    if (!prevision.id) return;

    this.previsionASupprimer = prevision;

    this.erreurModal.set('');
    this.message.set('');

    this.modalSuppression.set(true);

  }

  // Annuler la suppression

  fermerSuppression(): void {

    if (this.enCours()) return;

    this.modalSuppression.set(false);

    this.previsionASupprimer = null;

    this.erreurModal.set('');

  }

  // Supprimer définitivement

  confirmerSuppression(): void {

    const id = this.previsionASupprimer?.id;

    if (!id || this.enCours()) return;

    this.enCours.set(true);

    this.erreurModal.set('');

    this.meteoService.deletePrevision(id).subscribe({

      next: () => {

        this.enCours.set(false);

        this.fermerSuppression();

        this.message.set(
          'Prévision supprimée avec succès.'
        );

        this.charger();

      },

      error: () => {

        this.erreurModal.set(
          'Impossible de supprimer la prévision.'
        );

        this.enCours.set(false);

      }

    });

  }

  // Images météorologiques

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

  // Conditions météorologiques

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

  // Format de la date

  formatDate(date: string): string {

    if (!date) return '';

    return date.split('-').reverse().join('/');

  }

  // Fermer avec Echap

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