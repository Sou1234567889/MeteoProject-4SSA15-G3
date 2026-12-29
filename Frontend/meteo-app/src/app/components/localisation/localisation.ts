import {
  Component, OnInit, inject, signal, computed
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { forkJoin, Observable } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import {
  Localisation as LocalisationService
} from '../../services/localisation';

import {
  Pays, Region, Ville, Continent, VilleMeteo
} from '../../models/localisation.model';

type Onglet = 'pays' | 'regions' | 'villes';

@Component({
  selector: 'app-localisation',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './localisation.html',
  styleUrl: './localisation.css'
})
export class Localisation implements OnInit {

  private service = inject(LocalisationService);
  private route = inject(ActivatedRoute);

  pays = signal<Pays[]>([]);
  regions = signal<Region[]>([]);
  villes = signal<Ville[]>([]);

  onglet = signal<Onglet>('villes');
  recherche = signal('');
  filtrePays = signal<number | null>(null);
  filtreRegion = signal<number | null>(null);
  filtreContinent = signal('');

  chargement = signal(false);
  enCours = signal(false);
  erreur = signal('');
  message = signal('');
  erreurModal = signal('');

  modalOuvert = signal(false);
  modalSuppression = signal(false);

  // Meteo d'une ville (endpoint /api/villes/{id}/meteo)
  modalMeteo = signal(false);
  meteoChargement = signal(false);
  meteoErreur = signal('');
  villeMeteo = signal<VilleMeteo | null>(null);

  idModification: number | null = null;
  idSuppression: number | null = null;
  nomSuppression = '';

  continents = Object.values(Continent);

  formulaire = {
    nom: '',
    code: '',
    continent: Continent.AFRIQUE,
    paysId: null as number | null,
    regionId: null as number | null,
    latitude: null as number | null,
    longitude: null as number | null
  };

  totalPays = computed(() => this.pays().length);
  totalRegions = computed(() => this.regions().length);
  totalVilles = computed(() => this.villes().length);

  paysFiltres = computed(() =>
    this.pays().filter(p =>
      p.nom.toLowerCase().includes(
        this.recherche().toLowerCase().trim()
      ) &&
      (!this.filtreContinent() ||
        p.continent === this.filtreContinent())
    )
  );

  regionsFiltrees = computed(() =>
    this.regions().filter(r =>
      r.nom.toLowerCase().includes(
        this.recherche().toLowerCase().trim()
      ) &&
      (this.filtrePays() === null ||
        r.paysId === this.filtrePays())
    )
  );

  villesFiltrees = computed(() =>
    this.villes().filter(v =>
      v.nom.toLowerCase().includes(
        this.recherche().toLowerCase().trim()
      ) &&
      (this.filtreRegion() === null ||
        v.regionId === this.filtreRegion())
    )
  );

  constructor() {
    this.route.queryParamMap
      .pipe(takeUntilDestroyed())
      .subscribe(params => {
        const recherche = params.get('recherche');

        if (recherche !== null) {
          this.changerOnglet('villes');
          this.recherche.set(recherche);
        }
      });
  }

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {

    this.chargement.set(true);
    this.erreur.set('');

    forkJoin({
      pays: this.service.getAllPays(),
      regions: this.service.getAllRegions(),
      villes: this.service.getAllVilles()
    }).subscribe({
      next: resultat => {
        this.pays.set(resultat.pays);
        this.regions.set(resultat.regions);
        this.villes.set(resultat.villes);
        this.chargement.set(false);
      },
      error: () => {
        this.erreur.set(
          'Impossible de récupérer les données géographiques.'
        );
        this.chargement.set(false);
      }
    });
  }

  changerOnglet(onglet: Onglet): void {

    if (this.modalOuvert() ||
        this.modalSuppression() ||
        this.enCours()) {
      return;
    }

    this.onglet.set(onglet);
    this.toutAfficher();
    this.message.set('');
  }

  toutAfficher(): void {
    this.recherche.set('');
    this.filtrePays.set(null);
    this.filtreRegion.set(null);
    this.filtreContinent.set('');
  }

  ouvrirAjout(): void {

    this.idModification = null;
    this.erreurModal.set('');

    this.formulaire = {
      nom: '',
      code: '',
      continent: Continent.AFRIQUE,
      paysId: null,
      regionId: null,
      latitude: null,
      longitude: null
    };

    this.modalOuvert.set(true);
  }

  modifierPays(pays: Pays): void {

    this.ouvrirAjout();

    this.idModification = pays.id;
    this.formulaire.nom = pays.nom;
    this.formulaire.code = pays.code;
    this.formulaire.continent = pays.continent;
  }

  modifierRegion(region: Region): void {

    this.ouvrirAjout();

    this.idModification = region.id;
    this.formulaire.nom = region.nom;
    this.formulaire.paysId = region.paysId;
  }

  modifierVille(ville: Ville): void {

    this.ouvrirAjout();

    this.idModification = ville.id;
    this.formulaire.nom = ville.nom;
    this.formulaire.regionId = ville.regionId;
    this.formulaire.latitude = ville.latitude;
    this.formulaire.longitude = ville.longitude;
  }

  fermerModal(): void {

    if (this.enCours()) return;

    this.modalOuvert.set(false);
    this.erreurModal.set('');
  }

  enregistrer(): void {

    if (this.enCours()) return;

    this.erreurModal.set('');

    const nom = this.formulaire.nom.trim();
    const id = this.idModification;

    if (!nom || nom.length > 100) {
      this.erreurModal.set(
        'Veuillez saisir un nom valide.'
      );
      return;
    }

    let requete: Observable<Pays | Region | Ville>;

    // PAYS

    if (this.onglet() === 'pays') {

      const code = this.formulaire.code
        .trim().toUpperCase();

      if (!/^[A-Z]{2,3}$/.test(code)) {
        this.erreurModal.set(
          'Le code doit contenir 2 ou 3 lettres.'
        );
        return;
      }

      const data = {
        nom,
        code,
        continent: this.formulaire.continent
      };

      requete = id !== null
        ? this.service.updatePays(id, data)
        : this.service.addPays(data);
    }

    // REGIONS

    else if (this.onglet() === 'regions') {

      const paysId = this.formulaire.paysId;

      if (paysId === null ||
          !this.pays().some(p => p.id === paysId)) {
        this.erreurModal.set(
          'Veuillez sélectionner un pays.'
        );
        return;
      }

      const data = { nom, paysId };

      requete = id !== null
        ? this.service.updateRegion(id, data)
        : this.service.addRegion(data);
    }

    // VILLES

    else {

      const regionId = this.formulaire.regionId;
      const latitude = this.formulaire.latitude;
      const longitude = this.formulaire.longitude;

      if (regionId === null ||
          !this.regions().some(r => r.id === regionId)) {
        this.erreurModal.set(
          'Veuillez sélectionner une région.'
        );
        return;
      }

      if (
        latitude === null ||
        longitude === null ||
        !Number.isFinite(latitude) ||
        !Number.isFinite(longitude) ||
        latitude < -90 ||
        latitude > 90 ||
        longitude < -180 ||
        longitude > 180
      ) {
        this.erreurModal.set(
          'Veuillez saisir des coordonnées valides.'
        );
        return;
      }

      const data = {
        nom,
        regionId,
        latitude,
        longitude
      };

      requete = id !== null
        ? this.service.updateVille(id, data)
        : this.service.addVille(data);
    }

    this.enCours.set(true);

    requete.subscribe({
      next: () => {

        this.enCours.set(false);
        this.modalOuvert.set(false);

        this.message.set(
          id !== null
            ? 'Modification effectuée avec succès.'
            : 'Ajout effectué avec succès.'
        );

        this.toutAfficher();
        this.charger();
      },

      error: err => {

        this.enCours.set(false);

        this.erreurModal.set(
          err.error?.message ||
          'Impossible d’enregistrer les données.'
        );
      }
    });
  }

  // METEO

  ouvrirMeteo(ville: Ville): void {

    this.villeMeteo.set(null);
    this.meteoErreur.set('');
    this.meteoChargement.set(true);
    this.modalMeteo.set(true);

    this.service.getVilleMeteo(ville.id).subscribe({
      next: data => {
        this.villeMeteo.set(data);
        this.meteoChargement.set(false);
      },
      error: err => {
        this.meteoChargement.set(false);
        this.meteoErreur.set(
          err.error?.message ||
          'Impossible de récupérer la météo de cette ville.'
        );
      }
    });
  }

  fermerMeteo(): void {

    if (this.meteoChargement()) return;

    this.modalMeteo.set(false);
    this.villeMeteo.set(null);
    this.meteoErreur.set('');
  }

  demanderSuppression(id: number, nom: string): void {

    this.idSuppression = id;
    this.nomSuppression = nom;
    this.erreurModal.set('');
    this.modalSuppression.set(true);
  }

  annulerSuppression(): void {

    if (this.enCours()) return;

    this.modalSuppression.set(false);
    this.idSuppression = null;
    this.erreurModal.set('');
  }

  confirmerSuppression(): void {

    if (this.idSuppression === null ||
        this.enCours()) return;

    const id = this.idSuppression;

    let requete: Observable<void>;

    if (this.onglet() === 'pays') {
      requete = this.service.deletePays(id);
    }

    else if (this.onglet() === 'regions') {
      requete = this.service.deleteRegion(id);
    }

    else {
      requete = this.service.deleteVille(id);
    }

    this.enCours.set(true);

    requete.subscribe({

      next: () => {

        this.enCours.set(false);
        this.modalSuppression.set(false);
        this.idSuppression = null;

        this.message.set(
          'Suppression effectuée avec succès.'
        );

        this.charger();
      },

      error: err => {

        this.enCours.set(false);

        this.erreurModal.set(
          err.error?.message ||
          'Impossible de supprimer cet élément.'
        );
      }
    });
  }

  nomPays(regionId: number): string {

    const region = this.regions().find(
      r => r.id === regionId
    );

    return region?.paysNom ?? '—';
  }

  nombreVillesRegion(regionId: number): number {

  return this.villes().filter(
    v => v.regionId === regionId
  ).length;

}

}