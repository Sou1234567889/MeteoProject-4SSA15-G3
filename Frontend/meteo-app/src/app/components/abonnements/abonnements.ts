import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';

import { Abonnements as AbonnementsService } from '../../services/abonnements';
import {
  AbonnementAlerte,
  AbonnementRequest,
  CategorieAbonnement,
  EurekaInstance,
  StatutAbonnement
} from '../../models/abonnements.model';

type Etat = 'attente' | 'ok' | 'erreur';

interface ResultatTest {
  etat: Etat;
  message: string;
  duree?: number;
}

@Component({
  selector: 'app-abonnements',
  standalone: true,
  imports: [FormsModule, DatePipe],
  templateUrl: './abonnements.html',
  styleUrl: './abonnements.css',
})
export class Abonnements implements OnInit {

  private service = inject(AbonnementsService);

  categories = Object.values(CategorieAbonnement);
  statuts = Object.values(StatutAbonnement);

  abonnements = signal<AbonnementAlerte[]>([]);
  instances = signal<EurekaInstance[]>([]);
  erreur = signal<string | null>(null);

  testEureka = signal<ResultatTest>({ etat: 'attente', message: 'Non teste' });
  testGateway = signal<ResultatTest>({ etat: 'attente', message: 'Non teste' });

  form: AbonnementRequest = {
    idUtilisateur: 1,
    idVille: 1,
    categorie: CategorieAbonnement.CHALEUR
  };

  ngOnInit(): void {
    this.testerConnexion();
  }

  // =========================
  // TEST DE CONNEXION
  // =========================

  testerConnexion(): void {
    this.testerEureka();
    this.testerGateway();
  }

  private testerEureka(): void {
    this.testEureka.set({ etat: 'attente', message: 'Test en cours...' });
    const debut = performance.now();
    this.service.getEurekaInstances().subscribe({
      next: list => {
        this.instances.set(list);
        const moi = list.find(i => i.app === 'ABONNEMENT');
        const duree = Math.round(performance.now() - debut);
        if (moi && moi.status === 'UP') {
          this.testEureka.set({ etat: 'ok', duree,
            message: `ABONNEMENT enregistre et UP (${moi.hostName}:${moi.port})` });
        } else if (moi) {
          this.testEureka.set({ etat: 'erreur', duree,
            message: `ABONNEMENT enregistre mais statut ${moi.status}` });
        } else {
          this.testEureka.set({ etat: 'erreur', duree,
            message: 'Eureka repond, mais ABONNEMENT n\'est pas enregistre' });
        }
      },
      error: () => this.testEureka.set({ etat: 'erreur',
        message: 'Eureka injoignable (http://localhost:8761)' })
    });
  }

  private testerGateway(): void {
    this.testGateway.set({ etat: 'attente', message: 'Test en cours...' });
    const debut = performance.now();
    this.service.getAll().subscribe({
      next: list => {
        this.abonnements.set(list);
        this.testGateway.set({ etat: 'ok', duree: Math.round(performance.now() - debut),
          message: `Gateway -> ABONNEMENT OK : ${list.length} abonnement(s) recu(s)` });
      },
      error: (e: HttpErrorResponse) => this.testGateway.set({ etat: 'erreur',
        message: this.messageErreur(e) })
    });
  }

  // =========================
  // CRUD
  // =========================

  charger(): void {
    this.service.getAll().subscribe({
      next: list => { this.abonnements.set(list); this.erreur.set(null); },
      error: e => this.erreur.set(this.messageErreur(e))
    });
  }

  creer(): void {
    this.service.create(this.form).subscribe({
      next: () => this.charger(),
      error: e => this.erreur.set(this.messageErreur(e))
    });
  }

  changerStatut(a: AbonnementAlerte, statut: StatutAbonnement): void {
    if (a.id == null) return;
    this.service.updateStatut(a.id, statut).subscribe({
      next: () => this.charger(),
      error: e => this.erreur.set(this.messageErreur(e))
    });
  }

  supprimer(a: AbonnementAlerte): void {
    if (a.id == null) return;
    this.service.delete(a.id).subscribe({
      next: () => this.charger(),
      error: e => this.erreur.set(this.messageErreur(e))
    });
  }

  private messageErreur(e: HttpErrorResponse): string {
    if (e.status === 0 || e.status === 504) return 'API Gateway injoignable (http://localhost:8085)';
    if (e.status === 503) return 'Gateway OK, mais ABONNEMENT introuvable dans Eureka (503)';
    if (e.status === 404) return 'Route /api/abonnements absente de la Gateway (404)';
    // Le backend renvoie des Problem Details (RFC 7807) : { title, detail, errors? }
    return `Erreur ${e.status} : ${e.error?.detail ?? e.error?.message ?? e.message}`;
  }
}
