
import {
  Component,
  OnInit,
  OnDestroy,
  signal,
  computed,
  inject,
  HostListener
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, interval, Subscription } from 'rxjs';

import { Alertes as AlertesService } from '../../services/alertes';
import { Localisation } from '../../services/localisation';

import {
  Alerte,
  TypeAlerte,
  SeuilAlerte,
  Severite
} from '../../models/alertes.model';

import { Ville } from '../../models/localisation.model';

type Onglet = 'alertes' | 'types' | 'seuils';

@Component({
  selector: 'app-alertes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './alertes.html',
  styleUrl: './alertes.css'
})
export class Alertes implements OnInit, OnDestroy {

  private service = inject(AlertesService);
  private localisation = inject(Localisation);

  private abonnement?: Subscription;

  // ==============================
  // DONNEES
  // ==============================

  alertes = signal<Alerte[]>([]);
  types = signal<TypeAlerte[]>([]);
  seuils = signal<SeuilAlerte[]>([]);
  villes = signal<Ville[]>([]);

  onglet = signal<Onglet>('alertes');

  chargement = signal(false);
  enCours = signal(false);

  erreur = signal('');
  erreurModal = signal('');
  message = signal('');

  modalOuvert = signal(false);
  modalSuppression = signal(false);

  severites = Object.values(Severite);

  // ==============================
  // FILTRES
  // ==============================

  filtreVille = signal('');
  filtreType = signal('');
  filtreSeverite = signal('');
  recherche = signal('');

  idModification: number | null = null;
  idSuppression: number | null = null;

  cibleModal: Onglet = 'alertes';
  cibleSuppression: Onglet = 'alertes';

  formulaireAlerte: Alerte = this.alerteVide();
  formulaireType: TypeAlerte = this.typeVide();
  formulaireSeuil: SeuilAlerte = this.seuilVide();

  // ==============================
  // STATISTIQUES
  // ==============================

  totalAlertes = computed(() => this.alertes().length);

  totalCritiques = computed(() =>
    this.alertes().filter(
      a => a.severite === Severite.CRITIQUE
    ).length
  );

  totalUrgences = computed(() =>
    this.alertes().filter(
      a => a.severite === Severite.URGENCE
    ).length
  );

  totalAvertissements = computed(() =>
    this.alertes().filter(
      a => a.severite === Severite.AVERTISSEMENT
    ).length
  );

  totalInfos = computed(() =>
    this.alertes().filter(
      a => a.severite === Severite.INFO
    ).length
  );

  totalVilles = computed(() =>
    new Set(this.alertes().map(a => a.idVille)).size
  );

  alertesFiltrees = computed(() => {

    const ville = this.filtreVille();
    const type = this.filtreType();
    const severite = this.filtreSeverite();
    const recherche = this.recherche().trim().toLowerCase();

    return this.alertes()
      .filter(a => {

        const villeOK =
          !ville || String(a.idVille) === ville;

        const typeOK =
          !type || String(a.idTypeAlerte) === type;

        const severiteOK =
          !severite || a.severite === severite;

        const rechercheOK =
          !recherche ||
          a.message.toLowerCase().includes(recherche) ||
          this.nomVille(a.idVille)
            .toLowerCase().includes(recherche) ||
          this.nomType(a.idTypeAlerte)
            .toLowerCase().includes(recherche);

        return villeOK && typeOK &&
          severiteOK && rechercheOK;
      })
      .sort((a, b) =>
        (b.dateCreation ?? '')
          .localeCompare(a.dateCreation ?? '')
      );
  });

  // ==============================
  // INITIALISATION
  // ==============================

  ngOnInit(): void {

    this.charger();

    // Recuperation automatique des alertes RabbitMQ
    this.abonnement = interval(10000).subscribe(() => {

      if (
        !this.modalOuvert() &&
        !this.modalSuppression() &&
        !this.enCours() &&
        !this.chargement()
      ) {
        this.actualiserAlertes();
      }
    });
  }

  ngOnDestroy(): void {
    this.abonnement?.unsubscribe();
  }

  charger(): void {

    this.chargement.set(true);
    this.erreur.set('');

    forkJoin({
      alertes: this.service.getAllAlertes(),
      types: this.service.getAllTypesAlertes(),
      seuils: this.service.getAllSeuilsAlertes(),
      villes: this.localisation.getAllVilles()
    }).subscribe({

      next: data => {

        this.alertes.set(data.alertes);
        this.types.set(data.types);
        this.seuils.set(data.seuils);

        this.villes.set(
          [...data.villes].sort(
            (a, b) => a.nom.localeCompare(b.nom)
          )
        );

        this.chargement.set(false);
      },

      error: () => {

        this.erreur.set(
          'Impossible de charger les données. Vérifiez Gateway et les microservices.'
        );

        this.chargement.set(false);
      }
    });
  }

  actualiserAlertes(): void {

    this.service.getAllAlertes().subscribe({

      next: data => {
        this.alertes.set(data);
      },

      error: () => {
        // Les anciennes donnees restent visibles.
      }
    });
  }

  changerOnglet(onglet: Onglet): void {

    this.onglet.set(onglet);
    this.message.set('');
    this.erreurModal.set('');
  }

  // ==============================
  // AFFICHAGE
  // ==============================

  nomVille(id: number): string {

    return this.villes().find(
      v => Number(v.id) === Number(id)
    )?.nom ?? `Ville ${id}`;
  }

  nomRegion(id: number): string {

    return this.villes().find(
      v => Number(v.id) === Number(id)
    )?.regionNom ?? '';
  }

  nomType(id: number): string {

    return this.types().find(
      t => Number(t.id) === Number(id)
    )?.nom ?? `Type ${id}`;
  }

  iconeType(nom: string): string {

    switch (nom.toUpperCase()) {

      case 'CHALEUR': return '🌡️';
      case 'VENT': return '💨';
      case 'PLUIE': return '🌧️';
      case 'ORAGE': return '⛈️';
      case 'NEIGE': return '❄️';
      case 'FROID': return '🥶';
      case 'HUMIDITE': return '💧';

      default: return '⚠️';
    }
  }

  libelleSeverite(severite: Severite): string {

    switch (severite) {

      case Severite.INFO:
        return 'Information';

      case Severite.AVERTISSEMENT:
        return 'Avertissement';

      case Severite.CRITIQUE:
        return 'Critique';

      case Severite.URGENCE:
        return 'Urgence';

      default:
        return severite;
    }
  }

  classeSeverite(severite: Severite): string {
    return severite.toLowerCase();
  }

  pourcentage(nombre: number): number {

    return this.totalAlertes() === 0
      ? 0
      : nombre / this.totalAlertes() * 100;
  }

  reinitialiserFiltres(): void {

    this.filtreVille.set('');
    this.filtreType.set('');
    this.filtreSeverite.set('');
    this.recherche.set('');
  }

  // ==============================
  // FORMULAIRES VIDES
  // ==============================

  private alerteVide(): Alerte {

    return {
      idVille: 0,
      idTypeAlerte: 0,
      message: '',
      severite: Severite.INFO
    };
  }

  private typeVide(): TypeAlerte {

    return {
      nom: '',
      description: '',
      icone: ''
    };
  }

  private seuilVide(): SeuilAlerte {

    return {
      idTypeAlerte: 0,
      valeurMin: 0,
      valeurMax: 0,
      unite: ''
    };
  }

  // ==============================
  // MODALES AJOUT
  // ==============================

  ouvrirAjout(): void {

    this.idModification = null;
    this.cibleModal = this.onglet();

    this.erreurModal.set('');
    this.message.set('');

    this.formulaireAlerte = this.alerteVide();
    this.formulaireType = this.typeVide();
    this.formulaireSeuil = this.seuilVide();

    this.modalOuvert.set(true);
  }

  // ==============================
  // MODALES MODIFICATION
  // ==============================

  modifierAlerte(alerte: Alerte): void {

    if (alerte.id == null) return;

    this.cibleModal = 'alertes';
    this.idModification = alerte.id;

    this.formulaireAlerte = { ...alerte };

    this.erreurModal.set('');
    this.modalOuvert.set(true);
  }

  modifierType(type: TypeAlerte): void {

    if (type.id == null) return;

    this.cibleModal = 'types';
    this.idModification = type.id;

    this.formulaireType = { ...type };

    this.erreurModal.set('');
    this.modalOuvert.set(true);
  }

  modifierSeuil(seuil: SeuilAlerte): void {

    if (seuil.id == null) return;

    this.cibleModal = 'seuils';
    this.idModification = seuil.id;

    this.formulaireSeuil = { ...seuil };

    this.erreurModal.set('');
    this.modalOuvert.set(true);
  }

  fermerModal(): void {

    if (this.enCours()) return;

    this.modalOuvert.set(false);
    this.erreurModal.set('');
  }

  // ==============================
  // ENREGISTREMENT
  // ==============================

  enregistrer(): void {

    this.erreurModal.set('');

    if (this.cibleModal === 'alertes') {
      this.enregistrerAlerte();
    }

    else if (this.cibleModal === 'types') {
      this.enregistrerType();
    }

    else {
      this.enregistrerSeuil();
    }
  }

  private enregistrerAlerte(): void {

    const data = {
      ...this.formulaireAlerte,
      message: this.formulaireAlerte.message.trim()
    };

    if (
      !this.villes().some(v => v.id === data.idVille) ||
      !this.types().some(t => t.id === data.idTypeAlerte) ||
      !data.message ||
      data.message.length > 255 ||
      !data.severite
    ) {

      this.erreurModal.set(
        'Veuillez sélectionner une ville, un type et une sévérité, puis saisir un message valide.'
      );

      return;
    }

    this.enCours.set(true);

    const requete = this.idModification === null

      ? this.service.addAlerte(data)

      : this.service.updateAlerte(
          this.idModification, data
        );

    requete.subscribe({

      next: () =>
        this.succes('Alerte enregistrée avec succès.'),

      error: err =>
        this.echec(err)
    });
  }

  private enregistrerType(): void {

    const data = {

      ...this.formulaireType,

      nom: this.formulaireType.nom
        .trim().toUpperCase(),

      description: this.formulaireType.description.trim(),

      icone: this.formulaireType.icone?.trim() ?? ''
    };

    if (!data.nom || !data.description) {

      this.erreurModal.set(
        'Le nom et la description sont obligatoires.'
      );

      return;
    }

    const existe = this.types().some(
      t => t.nom.toUpperCase() === data.nom &&
           t.id !== this.idModification
    );

    if (existe) {

      this.erreurModal.set(
        'Ce type d’alerte existe déjà.'
      );

      return;
    }

    this.enCours.set(true);

    const requete = this.idModification === null

      ? this.service.addTypeAlerte(data)

      : this.service.updateTypeAlerte(
          this.idModification, data
        );

    requete.subscribe({

      next: () =>
        this.succes('Type enregistré avec succès.'),

      error: err =>
        this.echec(err)
    });
  }

  private enregistrerSeuil(): void {

    const data = {
      ...this.formulaireSeuil,
      unite: this.formulaireSeuil.unite.trim()
    };

    if (
      !this.types().some(t => t.id === data.idTypeAlerte) ||
      !data.unite ||
      !Number.isFinite(data.valeurMin) ||
      !Number.isFinite(data.valeurMax) ||
      data.valeurMin > data.valeurMax
    ) {

      this.erreurModal.set(
        'Vérifiez le type, les valeurs du seuil et son unité.'
      );

      return;
    }

    this.enCours.set(true);

    const requete = this.idModification === null

      ? this.service.addSeuilAlerte(data)

      : this.service.updateSeuilAlerte(
          this.idModification, data
        );

    requete.subscribe({

      next: () =>
        this.succes('Seuil enregistré avec succès.'),

      error: err =>
        this.echec(err)
    });
  }

  private succes(texte: string): void {

    this.enCours.set(false);
    this.modalOuvert.set(false);
    this.modalSuppression.set(false);

    this.message.set(texte);

    this.charger();
  }

  private echec(err: any): void {

    this.enCours.set(false);

    this.erreurModal.set(
      err?.error?.message ||
      'Une erreur est survenue. Vérifiez les données et les relations existantes.'
    );
  }

  // ==============================
  // SUPPRESSION
  // ==============================

  demanderSuppression(
    cible: Onglet,
    id?: number
  ): void {

    if (id == null) return;

    this.cibleSuppression = cible;
    this.idSuppression = id;

    this.erreurModal.set('');
    this.modalSuppression.set(true);
  }

  fermerSuppression(): void {

    if (this.enCours()) return;

    this.modalSuppression.set(false);
    this.erreurModal.set('');
  }

  confirmerSuppression(): void {

    if (this.idSuppression === null) return;

    const id = this.idSuppression;

    if (this.cibleSuppression === 'types') {

      const utilise =
        this.alertes().some(a => a.idTypeAlerte === id) ||
        this.seuils().some(s => s.idTypeAlerte === id);

      if (utilise) {

        this.erreurModal.set(
          'Ce type est utilisé par des alertes ou des seuils. Supprimez d’abord les éléments associés.'
        );

        return;
      }
    }

    this.enCours.set(true);

    const requete =

      this.cibleSuppression === 'alertes'

        ? this.service.deleteAlerte(id)

        : this.cibleSuppression === 'types'

          ? this.service.deleteTypeAlerte(id)

          : this.service.deleteSeuilAlerte(id);

    requete.subscribe({

      next: () =>
        this.succes('Suppression effectuée avec succès.'),

      error: err =>
        this.echec(err)
    });
  }

  @HostListener('document:keydown.escape')
  fermerAvecEscape(): void {

    this.fermerModal();
    this.fermerSuppression();
  }
}
