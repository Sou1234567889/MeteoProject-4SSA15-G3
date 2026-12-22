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
  HistoriqueMeteo
} from '../../models/meteo.model';

import {
  Ville
} from '../../models/localisation.model';

@Component({
  selector: 'app-historique',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './historique.html',
  styleUrl: './historique.css'
})
export class Historique implements OnInit {

  private meteoService = inject(MeteoService);

  private localisationService = inject(LocalisationService);

  // Données

  donnees = signal<HistoriqueMeteo[]>([]);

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

  // Filtres automatiques

  rechercheVille = signal('');
  dateDebut = signal('');
  dateFin = signal('');

  idModification: string | null = null;

  historiqueASupprimer: HistoriqueMeteo | null = null;

  formulaire: HistoriqueMeteo = this.formulaireVide();

  // Vérification de la période

  erreurPeriode = computed(() => {

    if (
      this.dateDebut() &&
      this.dateFin() &&
      this.dateDebut() > this.dateFin()
    ) {

      return 'La date de début doit précéder la date de fin.';

    }

    return '';

  });

  // Filtrage automatique

  historiques = computed(() => {

    if (this.erreurPeriode()) return [];

    const ville = this.rechercheVille();
    const debut = this.dateDebut();
    const fin = this.dateFin();

    return this.donnees()
      .filter(h =>

        (!ville || String(h.idVille) === ville) &&
        (!debut || h.date >= debut) &&
        (!fin || h.date <= fin)

      )
      .sort(
        (a, b) => a.date.localeCompare(b.date)
      );

  });

  // Statistiques dynamiques

  total = computed(() =>
    this.historiques().length
  );

  nombreVilles = computed(() =>

    new Set(
      this.historiques().map(h => h.idVille)
    ).size

  );

  temperatureMoyenne = computed(() => {

    const liste = this.historiques();

    if (!liste.length) return '—';

    return (
      liste.reduce(
        (somme, h) => somme + h.tempMoyenne,
        0
      ) / liste.length
    ).toFixed(1) + '°C';

  });

  precipitationTotale = computed(() => {

    if (!this.historiques().length) return '—';

    return this.historiques().reduce(
      (somme, h) => somme + h.precipitation,
      0
    ).toFixed(1) + ' mm';

  });

  // Graphiques

  graphique = computed(() => {

    const liste = this.historiques();

    if (
      new Set(
        liste.map(h => h.idVille)
      ).size !== 1
    ) {

      return [];

    }

    return liste.slice(-14);

  });

  maximumPluie = computed(() =>

    Math.max(
      1,
      ...this.graphique().map(h => h.precipitation)
    )

  );

  hauteurPluie(valeur: number): number {

    return (valeur / this.maximumPluie()) * 140;

  }

  // Graphique linéaire

  pointsTemperature = computed(() => {

    const liste = this.graphique();

    if (!liste.length) return [];

    const min = Math.min(
      ...liste.map(h => h.tempMoyenne)
    ) - 2;

    const max = Math.max(
      ...liste.map(h => h.tempMoyenne)
    ) + 2;

    return liste.map((h, i) => ({

      x: liste.length === 1
        ? 300
        : 40 + i * (520 / (liste.length - 1)),

      y: 170 -
        ((h.tempMoyenne - min) / (max - min)) * 130,

      temperature: h.tempMoyenne,

      date: this.formatDate(h.date).slice(0, 5)

    }));

  });

  ligneTemperature = computed(() =>

    this.pointsTemperature()
      .map(p => `${p.x},${p.y}`)
      .join(' ')

  );

  // Initialisation

  ngOnInit(): void {

    this.chargerVilles();
    this.charger();

  }

  // Récupérer les villes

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

  // Nom réel de la ville

  nomVille(idVille: string): string {

    const ville = this.villes().find(
      v => String(v.id) === String(idVille)
    );

    return ville?.nom ?? `Ville ${idVille}`;

  }

  // Nom de la région

  nomRegion(idVille: string): string {

    const ville = this.villes().find(
      v => String(v.id) === String(idVille)
    );

    return ville?.regionNom ?? '—';

  }

  // Vérifier si la ville existe

  villeExiste(idVille: string): boolean {

    return this.villes().some(
      v => String(v.id) === String(idVille)
    );

  }

  // Date actuelle

  dateAujourdhui(): string {

    const maintenant = new Date();

    return maintenant.getFullYear() + '-' +
      String(
        maintenant.getMonth() + 1
      ).padStart(2, '0') + '-' +
      String(
        maintenant.getDate()
      ).padStart(2, '0');

  }

  // Formulaire vide

  formulaireVide(): HistoriqueMeteo {

    return {

      idVille: '',
      date: this.dateAujourdhui(),
      tempMoyenne: 0,
      precipitation: 0

    };

  }

  // Charger les observations

  charger(): void {

    if (this.chargement()) return;

    this.chargement.set(true);
    this.erreur.set('');

    this.meteoService.getAllHistoriques().subscribe({

      next: data => {

        this.donnees.set(data);
        this.chargement.set(false);

      },

      error: () => {

        this.donnees.set([]);

        this.erreur.set(
          'Impossible de charger les données historiques.'
        );

        this.chargement.set(false);

      }

    });

  }

  // Filtrage automatique par ville

  changerVille(idVille: string): void {

    this.rechercheVille.set(idVille);
    this.message.set('');

  }

  // Filtrage automatique par date

  changerDateDebut(date: string): void {

    this.dateDebut.set(date);
    this.message.set('');

  }

  changerDateFin(date: string): void {

    this.dateFin.set(date);
    this.message.set('');

  }

  // Effacer les dates

  effacerDateDebut(): void {

    this.dateDebut.set('');

  }

  effacerDateFin(): void {

    this.dateFin.set('');

  }

  // Ajouter

  ouvrirAjout(): void {

    this.idModification = null;

    this.formulaire = this.formulaireVide();

    if (
      this.villeExiste(this.rechercheVille())
    ) {

      this.formulaire.idVille =
        this.rechercheVille();

    }

    this.erreurModal.set('');
    this.message.set('');

    this.modalOuvert.set(true);

  }

  // Modifier

  modifier(historique: HistoriqueMeteo): void {

    if (!historique.id) return;

    this.idModification = historique.id;

    this.formulaire = {

      ...historique,
      idVille: String(historique.idVille)

    };

    this.erreurModal.set('');
    this.message.set('');

    this.modalOuvert.set(true);

  }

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

    const data: HistoriqueMeteo = {

      idVille: String(this.formulaire.idVille).trim(),
      date: this.formulaire.date,
      tempMoyenne: this.formulaire.tempMoyenne,
      precipitation: this.formulaire.precipitation

    };

    if (!this.villeExiste(data.idVille)) {

      this.erreurModal.set(
        'Veuillez sélectionner une ville valide.'
      );

      return;

    }

    if (
      !data.date ||
      !Number.isFinite(data.tempMoyenne) ||
      !Number.isFinite(data.precipitation)
    ) {

      this.erreurModal.set(
        'Veuillez vérifier les informations saisies.'
      );

      return;

    }

    if (data.precipitation < 0) {

      this.erreurModal.set(
        'Les précipitations ne peuvent pas être négatives.'
      );

      return;

    }

    if (data.date > this.dateAujourdhui()) {

      this.erreurModal.set(
        'Une observation historique ne peut pas avoir une date future.'
      );

      return;

    }

    this.enCours.set(true);

    const modification =
      this.idModification !== null;

    const requete = this.idModification

      ? this.meteoService.updateHistorique(
          this.idModification,
          data
        )

      : this.meteoService.addHistorique(data);

    requete.subscribe({

      next: () => {

        this.enCours.set(false);

        this.fermerModal();

        this.message.set(

          modification
            ? 'Observation modifiée avec succès.'
            : 'Observation ajoutée avec succès.'

        );

        this.rechercheVille.set(data.idVille);

        this.dateDebut.set('');
        this.dateFin.set('');

        this.charger();

      },

      error: () => {

        this.erreurModal.set(
          'Impossible d’enregistrer cette observation.'
        );

        this.enCours.set(false);

      }

    });

  }

  // Suppression

  ouvrirSuppression(historique: HistoriqueMeteo): void {

    if (!historique.id) return;

    this.historiqueASupprimer = historique;

    this.erreurModal.set('');
    this.message.set('');

    this.modalSuppression.set(true);

  }

  fermerSuppression(): void {

    if (this.enCours()) return;

    this.modalSuppression.set(false);

    this.historiqueASupprimer = null;

    this.erreurModal.set('');

  }

  confirmerSuppression(): void {

    const id = this.historiqueASupprimer?.id;

    if (!id || this.enCours()) return;

    this.enCours.set(true);
    this.erreurModal.set('');

    this.meteoService.deleteHistorique(id).subscribe({

      next: () => {

        this.enCours.set(false);

        this.fermerSuppression();

        this.message.set(
          'Observation supprimée avec succès.'
        );

        this.charger();

      },

      error: () => {

        this.erreurModal.set(
          'Impossible de supprimer cette observation.'
        );

        this.enCours.set(false);

      }

    });

  }

  // Format de date

  formatDate(date: string): string {

    return date
      ? date.split('-').reverse().join('/')
      : '';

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