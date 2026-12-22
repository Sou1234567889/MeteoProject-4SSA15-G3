
import {
  Component,
  OnInit,
  OnDestroy,
  inject,
  signal
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, interval, Subscription, Observable } from 'rxjs';

import {
  Statistiques as StatistiquesService
} from '../../services/statistiques';

import { Localisation } from '../../services/localisation';
import { Ville } from '../../models/localisation.model';

import {
  TypePeriode,
  StatistiqueVille,
  StatistiqueVilleRequest,
  RapportStatistique,
  RapportRequest,
  TendanceResponse
} from '../../models/statistiques.model';

@Component({
  selector: 'app-statistiques',
  imports: [CommonModule, FormsModule],
  templateUrl: './statistiques.html',
  styleUrl: './statistiques.css'
})
export class Statistiques implements OnInit, OnDestroy {

  private service = inject(StatistiquesService);
  private localisation = inject(Localisation);
  private subscriptions = new Subscription();
  private tendanceSub?: Subscription;
  private chargementEnCours = false;

  statistiques = signal<StatistiqueVille[]>([]);
  rapports = signal<RapportStatistique[]>([]);
  villes = signal<Ville[]>([]);
  tendance = signal<TendanceResponse | null>(null);

  loading = signal(false);
  saving = signal(false);
  erreur = signal('');
  succes = signal('');

  periodes = Object.values(TypePeriode);

  onglet = 'dashboard';
  villeSelectionnee = '';
  periodeSelectionnee = '';

  modalStatistique = false;
  modalRapport = false;

  statistiqueId: string | null = null;
  rapportId: string | null = null;

  rapportDetail = signal<RapportStatistique | null>(null);

  formulaire = this.nouvelleStatistique();
  formulaireRapport = this.nouveauRapport();

  ngOnInit(): void {
    this.chargerDonnees();

    this.subscriptions.add(
      interval(10000).subscribe(() => {
        if (!this.modalStatistique &&
            !this.modalRapport &&
            !this.saving()) {
          this.chargerDonnees(false);
        }
      })
    );
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
    this.tendanceSub?.unsubscribe();
  }

  chargerDonnees(afficherLoading = true): void {
    if (this.chargementEnCours) return;

    this.chargementEnCours = true;

    if (afficherLoading) {
      this.loading.set(true);
    }

    this.subscriptions.add(
      forkJoin({
        statistiques: this.service.getAllStatistiques(),
        rapports: this.service.getAllRapports(),
        villes: this.localisation.getAllVilles()
      }).subscribe({
        next: data => {
          this.statistiques.set(data.statistiques);
          this.rapports.set(data.rapports);
          this.villes.set(data.villes);
          this.loading.set(false);
          this.chargementEnCours = false;
          this.erreur.set('');
          this.chargerTendance();
        },
        error: () => {
          this.loading.set(false);
          this.chargementEnCours = false;
          this.erreur.set(
            'Impossible de charger les données.'
          );
        }
      })
    );
  }

  chargerTendance(): void {
    this.tendanceSub?.unsubscribe();
    this.tendance.set(null);

    if (!this.villeSelectionnee) return;

    this.tendanceSub = this.service
      .getTendancesByVille(this.villeSelectionnee)
      .subscribe({
        next: data => this.tendance.set(data),
        error: err => {
          if (err.status !== 404) {
            this.erreur.set(
              'Impossible de charger la tendance.'
            );
          }
        }
      });
  }

  changerVille(): void {
    this.chargerTendance();
  }

  nomVille(idVille: string): string {
    return this.villes().find(
      v => String(v.id) === String(idVille)
    )?.nom ?? `Ville ${idVille}`;
  }

  libellePeriode(periode: string): string {
    const labels: Record<string, string> = {
      JOUR: 'Jour',
      SEMAINE: 'Semaine',
      MOIS: 'Mois',
      ANNEE: 'Année'
    };

    return labels[periode] ?? periode;
  }

  get statistiquesFiltrees(): StatistiqueVille[] {
    return this.statistiques().filter(s =>
      (!this.villeSelectionnee ||
        String(s.idVille) === this.villeSelectionnee) &&
      (!this.periodeSelectionnee ||
        s.periode === this.periodeSelectionnee)
    );
  }

  get rapportsFiltres(): RapportStatistique[] {
    return this.rapports().filter(r =>
      (!this.villeSelectionnee ||
        String(r.idVille) === this.villeSelectionnee) &&
      (!this.periodeSelectionnee ||
        r.periode === this.periodeSelectionnee)
    );
  }

  resetFiltres(): void {
    this.villeSelectionnee = '';
    this.periodeSelectionnee = '';
    this.chargerTendance();
  }

  get nombreMesures(): number {
    return this.statistiquesFiltrees.length;
  }

  get moyenneGlobale(): number {
    const liste = this.statistiquesFiltrees;

    return liste.length
      ? liste.reduce((total, s) =>
          total + s.tempMoyenne, 0
        ) / liste.length
      : 0;
  }

  get minGlobal(): number {
    const liste = this.statistiquesFiltrees;
    return liste.length
      ? Math.min(...liste.map(s => s.tempMin))
      : 0;
  }

  get maxGlobal(): number {
    const liste = this.statistiquesFiltrees;
    return liste.length
      ? Math.max(...liste.map(s => s.tempMax))
      : 0;
  }

  get nombreVilles(): number {
    return new Set(
      this.statistiquesFiltrees.map(s => s.idVille)
    ).size;
  }

  get cumulPluie(): number {
    return this.statistiquesFiltrees.reduce(
      (total, s) => total + s.cumulPluie, 0
    );
  }

  get tendanceTemperature(): string {
    if (!this.villeSelectionnee) {
      return 'Sélectionner une ville';
    }

    return this.tendance()?.tendanceTemperature
      ?? 'Non disponible';
  }

  get donneesGraphique(): StatistiqueVille[] {
    return [...this.statistiquesFiltrees]
      .sort((a, b) =>
        (a.dateCalcul ?? '').localeCompare(
          b.dateCalcul ?? ''
        )
      ).slice(-20);
  }

  get graphiqueMin(): number {
    return Math.min(
      0, ...this.donneesGraphique.map(s => s.tempMoyenne)
    );
  }

  get graphiqueMax(): number {
    return Math.max(
      1, ...this.donneesGraphique.map(s => s.tempMoyenne)
    );
  }

  get ligneZero(): number {
    return this.positionTemperature(0);
  }

  positionTemperature(value: number): number {
    return (
      (value - this.graphiqueMin) /
      (this.graphiqueMax - this.graphiqueMin)
    ) * 100;
  }

  hauteurBarre(value: number): number {
    return Math.abs(
      this.positionTemperature(value) - this.ligneZero
    );
  }

  positionBarre(value: number): number {
    return Math.min(
      this.positionTemperature(value), this.ligneZero
    );
  }

  nouvelleStatistique(): StatistiqueVilleRequest {
    return {
      idVille: '',
      idRapport: null,
      periode: TypePeriode.JOUR,
      tempMin: 0,
      tempMoyenne: 0,
      tempMax: 0,
      cumulPluie: 0
    };
  }

  ouvrirAjout(): void {
    this.statistiqueId = null;
    this.formulaire = this.nouvelleStatistique();
    this.formulaire.idVille = this.villeSelectionnee;
    this.erreur.set('');
    this.modalStatistique = true;
  }

  ouvrirModification(s: StatistiqueVille): void {
    this.statistiqueId = s.id ?? null;

    this.formulaire = {
      idVille: s.idVille,
      idRapport: s.idRapport ?? null,
      periode: s.periode,
      tempMin: s.tempMin,
      tempMoyenne: s.tempMoyenne,
      tempMax: s.tempMax,
      cumulPluie: s.cumulPluie
    };

    this.erreur.set('');
    this.modalStatistique = true;
  }

  fermerModalStatistique(): void {
    this.modalStatistique = false;
    this.statistiqueId = null;
  }

  sauvegarderStatistique(): void {
    if (this.saving()) return;

    const f = this.formulaire;

    if (!f.idVille) {
      this.erreur.set('Sélectionnez une ville.');
      return;
    }

    if (![f.tempMin, f.tempMoyenne, f.tempMax,
          f.cumulPluie].every(Number.isFinite)) {
      this.erreur.set('Saisissez des valeurs valides.');
      return;
    }

    if (f.tempMin > f.tempMoyenne ||
        f.tempMoyenne > f.tempMax) {
      this.erreur.set(
        'Respectez : minimum ≤ moyenne ≤ maximum.'
      );
      return;
    }

    if (f.cumulPluie < 0) {
      this.erreur.set('Le cumul de pluie doit être positif.');
      return;
    }

    const requete = this.statistiqueId
      ? this.service.modifierStatistique(
          this.statistiqueId, f
        )
      : this.service.ajouterStatistique(f);

    this.executer(
      requete,
      'Statistique enregistrée.',
      () => this.fermerModalStatistique()
    );
  }

  supprimerStatistique(s: StatistiqueVille): void {
    if (!s.id || this.saving()) return;

    if (!confirm('Supprimer cette statistique ?')) return;

    this.executer(
      this.service.supprimerStatistique(s.id),
      'Statistique supprimée.'
    );
  }

  nouveauRapport(): RapportRequest {
    const now = new Date();
    const date = [
      now.getFullYear(),
      String(now.getMonth() + 1).padStart(2, '0'),
      String(now.getDate()).padStart(2, '0')
    ].join('-');

    return {
      idVille: '',
      debut: date,
      fin: date,
      periode: TypePeriode.JOUR
    };
  }

  ouvrirAjoutRapport(): void {
    this.rapportId = null;
    this.formulaireRapport = this.nouveauRapport();
    this.formulaireRapport.idVille = this.villeSelectionnee;
    this.erreur.set('');
    this.modalRapport = true;
  }

  ouvrirModificationRapport(r: RapportStatistique): void {
    this.rapportId = r.id ?? null;

    this.formulaireRapport = {
      idVille: r.idVille,
      debut: r.debut,
      fin: r.fin,
      periode: r.periode
    };

    this.erreur.set('');
    this.modalRapport = true;
  }

  fermerModalRapport(): void {
    this.modalRapport = false;
    this.rapportId = null;
  }

  sauvegarderRapport(): void {
    if (this.saving()) return;

    const f = this.formulaireRapport;

    if (!f.idVille || !f.debut || !f.fin) {
      this.erreur.set('Remplissez tous les champs.');
      return;
    }

    if (f.debut > f.fin) {
      this.erreur.set('Intervalle de dates invalide.');
      return;
    }

    const requete = this.rapportId
      ? this.service.modifierRapport(this.rapportId, f)
      : this.service.genererRapport(f);

    this.executer(
      requete,
      'Rapport enregistré.',
      () => this.fermerModalRapport()
    );
  }

  voirRapport(r: RapportStatistique): void {
    if (!r.id) return;

    this.subscriptions.add(
      this.service.getRapportById(r.id).subscribe({
        next: data => this.rapportDetail.set(data),
        error: () => this.erreur.set(
          'Impossible de charger le rapport.'
        )
      })
    );
  }

  supprimerRapport(r: RapportStatistique): void {
    if (!r.id || this.saving()) return;

    if (!confirm(
      'Supprimer ce rapport et ses statistiques associées ?'
    )) return;

    this.executer(
      this.service.supprimerRapport(r.id),
      'Rapport supprimé.'
    );
  }

  private executer<T>(
    requete: Observable<T>,
    message: string,
    callback?: () => void
  ): void {

    this.saving.set(true);
    this.erreur.set('');
    this.succes.set('');

    this.subscriptions.add(
      requete.subscribe({
        next: () => {
          this.saving.set(false);
          callback?.();
          this.succes.set(message);
          this.chargerDonnees();
        },
        error: err => {
          this.saving.set(false);
          this.erreur.set(
            err.error?.message ?? 'Une erreur est survenue.'
          );
        }
      })
    );
  }
}
