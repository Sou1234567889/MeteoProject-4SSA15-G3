
import {
  Component,
  inject,
  OnInit,
  OnDestroy,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  timer,
  Subscription,
  EMPTY,
  forkJoin,
  of
} from 'rxjs';

import {
  exhaustMap,
  expand,
  reduce,
  catchError
} from 'rxjs/operators';

import {
  NotificationService,
  Notification
} from '../../services/notifications';

import { ProfileService } from '../../services/profile';

@Component({
  selector: 'app-notifications',
  imports: [CommonModule, FormsModule],
  templateUrl: './notifications.html',
  styleUrl: './notifications.css'
})
export class Notifications implements OnInit, OnDestroy {

  private readonly notificationService =
    inject(NotificationService);

  private readonly profileService =
    inject(ProfileService);

  private readonly cdr = inject(ChangeDetectorRef);

  notifications: Notification[] = [];

  recherche = '';
  filtre = 'TOUTES';
  filtreType = 'TOUS';

  chargement = true;
  erreur = '';

  private polling?: Subscription;
  private readonly operations = new Subscription();

  get total(): number {
    return this.notifications.length;
  }

  get nonLues(): number {
    return this.notifications.filter(
      n => n.statut === 'ENVOYEE'
    ).length;
  }

  get lues(): number {
    return this.notifications.filter(
      n => n.statut === 'LUE'
    ).length;
  }

  get notificationsFiltrees(): Notification[] {

    return this.notifications.filter(n => {

      const correspondRecherche =
        n.message.toLowerCase().includes(
          this.recherche.toLowerCase().trim()
        );

      const correspondStatut =
        this.filtre === 'TOUTES' ||
        n.statut === this.filtre;

      const correspondType =
        this.filtreType === 'TOUS' ||
        n.type === this.filtreType;

      return correspondRecherche &&
        correspondStatut &&
        correspondType;
    });
  }

  ngOnInit(): void {
    this.chargerNotifications();
  }

  ngOnDestroy(): void {
    this.polling?.unsubscribe();
    this.operations.unsubscribe();
  }

  chargerNotifications(): void {

    this.polling?.unsubscribe();

    this.polling = timer(0, 5000).pipe(

      exhaustMap(() => {

        const idUtilisateur =
          this.profileService.getIdUtilisateur();

        if (idUtilisateur == null) {

          this.erreur = 'Profil utilisateur indisponible.';
          this.chargement = false;
          this.cdr.markForCheck();

          return EMPTY;
        }

        return this.notificationService
          .getNotifications(idUtilisateur)
          .pipe(

            expand(page =>
              page.page < page.totalPages
                ? this.notificationService.getNotifications(
                    idUtilisateur,
                    page.page + 1
                  )
                : EMPTY
            ),

            reduce(
              (items: Notification[], page) =>
                [...items, ...page.items],
              [] as Notification[]
            ),

            catchError(error => {

              console.error(error);

              this.erreur =
                'Impossible de charger les notifications.';

              this.chargement = false;
              this.cdr.markForCheck();

              return EMPTY;
            })
          );
      })

    ).subscribe(items => {

      this.notifications = items
        .filter(n =>
          n.statut === 'ENVOYEE' ||
          n.statut === 'LUE'
        )
        .sort((a, b) => b.id - a.id);

      this.chargement = false;
      this.erreur = '';

      this.cdr.markForCheck();
    });
  }

  marquerCommeLue(notification: Notification): void {

    if (notification.statut !== 'ENVOYEE') {
      return;
    }

    this.operations.add(

      this.notificationService
        .marquerCommeLue(notification.id)
        .subscribe({

          next: resultat => {

            this.notifications =
              this.notifications.map(n =>
                n.id === resultat.id ? resultat : n
              );

            this.cdr.markForCheck();
          },

          error: error => {

            console.error(error);

            this.erreur =
              'Impossible de marquer la notification comme lue.';

            this.cdr.markForCheck();
          }
        })
    );
  }

  toutMarquerCommeLu(): void {

    const nonLues = this.notifications.filter(
      n => n.statut === 'ENVOYEE'
    );

    if (nonLues.length === 0) {
      return;
    }

    const requetes = nonLues.map(n =>

      this.notificationService
        .marquerCommeLue(n.id)
        .pipe(
          catchError(error => {

            console.error(error);

            return of(null);
          })
        )
    );

    this.operations.add(

      forkJoin(requetes).subscribe(resultats => {

        const notificationsModifiees =
          new Map<number, Notification>();

        resultats.forEach(n => {

          if (n) {
            notificationsModifiees.set(n.id, n);
          }
        });

        this.notifications = this.notifications.map(n =>
          notificationsModifiees.get(n.id) ?? n
        );

        if (resultats.some(n => n === null)) {
          this.erreur =
            'Certaines notifications n’ont pas été modifiées.';
        }

        this.cdr.markForCheck();
      })
    );
  }

  getTitre(message: string): string {

    const texte = message.toLowerCase();

    if (texte.includes('alerte')) {
      return 'Alerte météorologique';
    }

    if (texte.includes('abonnement')) {
      return 'Abonnement';
    }

    if (texte.includes('ville')) {
      return 'Nouvelle ville disponible';
    }

    if (texte.includes('bienvenue')) {
      return 'Bienvenue sur MeteoProject';
    }

    return 'Notification';
  }

  reinitialiserFiltres(): void {

    this.recherche = '';
    this.filtre = 'TOUTES';
    this.filtreType = 'TOUS';
  }
}
