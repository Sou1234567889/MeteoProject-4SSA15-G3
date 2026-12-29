
import {
  Component,
  inject,
  HostListener,
  ElementRef,
  OnInit,
  OnDestroy,
  ChangeDetectorRef
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import {
  Subscription,
  timer,
  EMPTY,
  forkJoin,
  of
} from 'rxjs';

import {
  exhaustMap,
  catchError,
  expand,
  reduce
} from 'rxjs/operators';

import { AuthService } from '../../services/auth';
import { ProfileService } from '../../services/profile';

import {
  NotificationService,
  Notification
} from '../../services/notifications';

interface NotificationHeader {
  id: number;
  titre: string;
  message: string;
  date: string;
  type: string;
  lue: boolean;
}

@Component({
  selector: 'app-header',
  imports: [FormsModule, RouterLink],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class Header implements OnInit, OnDestroy {

  recherche = '';

  notificationsOuvertes = false;
  sonActive = false;
  animationCloche = false;

  notifications: NotificationHeader[] = [];

  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);
  private readonly profileService = inject(ProfileService);
  private readonly notificationService = inject(NotificationService);
  private readonly elementRef = inject(ElementRef);
  private readonly cdr = inject(ChangeDetectorRef);

  private polling?: Subscription;
  private readonly operations = new Subscription();

  private premierChargement = true;
  private idsConnus = new Set<number>();
  private animationTimer?: ReturnType<typeof setTimeout>;

  get connected(): boolean {
    return this.authService.isAuthenticated();
  }

  get isAdmin(): boolean {
    return this.authService.isAdmin();
  }

  get username(): string {
    return this.authService.getUsername();
  }

  get role(): string {
    return this.isAdmin ? 'ADMIN' : 'USER';
  }

  get nombreNonLues(): number {
    return this.notifications.filter(n => !n.lue).length;
  }

  ngOnInit(): void {

    this.demarrerNotifications();
  }

  ngOnDestroy(): void {

    this.polling?.unsubscribe();
    this.operations.unsubscribe();

    clearTimeout(this.animationTimer);
  }

  demarrerNotifications(): void {

    this.polling?.unsubscribe();

    this.polling = timer(0, 5000).pipe(

      exhaustMap(() => {

        const idUtilisateur =
          this.profileService.getIdUtilisateur();

        if (!this.connected || idUtilisateur == null) {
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

              console.error(
                'Erreur chargement notifications',
                error
              );

              return EMPTY;
            })
          );
      })

    ).subscribe(items => {

      this.actualiserNotifications(items);
    });
  }

  actualiserNotifications(items: Notification[]): void {

    const visibles = items.filter(n =>
      n.statut === 'ENVOYEE' || n.statut === 'LUE'
    );

    const nouvelles = visibles.filter(n =>
      n.statut === 'ENVOYEE' &&
      !this.idsConnus.has(n.id)
    );

    if (!this.premierChargement && nouvelles.length > 0) {

      this.faireSonnerCloche();
      this.jouerSon();
    }

    visibles.forEach(n => this.idsConnus.add(n.id));

    this.notifications = visibles
      .sort((a, b) => b.id - a.id)
      .map(n => ({

        id: n.id,

        titre: this.getTitre(n.message),

        message: n.message,

        date: n.dateEnvoi
          ? new Date(n.dateEnvoi).toLocaleString('fr-FR')
          : '',

        type: this.getType(n.message, n.type),

        lue: n.statut === 'LUE'
      }));

    this.premierChargement = false;

    this.cdr.markForCheck();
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
      return 'Localisation';
    }

    if (texte.includes('bienvenue')) {
      return 'Bienvenue sur MeteoProject';
    }

    return 'Nouvelle notification';
  }

  getType(message: string, type: string): string {

    if (message.toLowerCase().includes('alerte')) {
      return 'ALERTE';
    }

    if (message.toLowerCase().includes('abonnement')) {
      return 'ABONNEMENT';
    }

    return type;
  }

  rechercher(): void {

    if (this.recherche.trim()) {

      this.router.navigate(['/localisation'], {
        queryParams: {
          recherche: this.recherche.trim()
        }
      });
    }
  }

  ouvrirNotifications(): void {

    this.notificationsOuvertes =
      !this.notificationsOuvertes;
  }

  fermerNotifications(): void {

    this.notificationsOuvertes = false;
  }

  marquerCommeLue(id: number): void {

    const notification =
      this.notifications.find(n => n.id === id);

    if (!notification || notification.lue) {
      return;
    }

    this.operations.add(

      this.notificationService
        .marquerCommeLue(id)
        .subscribe({

          next: resultat => {

            this.notifications = this.notifications.map(n =>
              n.id === id
                ? { ...n, lue: resultat.statut === 'LUE' }
                : n
            );

            this.cdr.markForCheck();
          },

          error: error => {

            console.error('Erreur lecture notification', error);
          }
        })
    );
  }

  toutMarquerCommeLu(): void {

    const nonLues =
      this.notifications.filter(n => !n.lue);

    if (nonLues.length === 0) {
      return;
    }

    const requetes = nonLues.map(n =>

      this.notificationService
        .marquerCommeLue(n.id)
        .pipe(

          catchError(error => {

            console.error('Erreur notification', n.id, error);

            return of(null);
          })
        )
    );

    this.operations.add(

      forkJoin(requetes).subscribe(resultats => {

        const idsLus = new Set(

          resultats
            .filter(n => n?.statut === 'LUE')
            .map(n => n!.id)
        );

        this.notifications = this.notifications.map(n =>
          idsLus.has(n.id)
            ? { ...n, lue: true }
            : n
        );

        this.cdr.markForCheck();
      })
    );
  }

  activerSon(): void {

    this.sonActive = !this.sonActive;

    if (this.sonActive) {
      this.jouerSon();
    }
  }

  faireSonnerCloche(): void {

    clearTimeout(this.animationTimer);

    this.animationCloche = true;

    this.cdr.markForCheck();

    this.animationTimer = setTimeout(() => {

      this.animationCloche = false;

      this.cdr.markForCheck();

    }, 700);
  }

  jouerSon(): void {

    if (!this.sonActive) {
      return;
    }

    try {

      const audioContext = new AudioContext();
      const oscillator = audioContext.createOscillator();
      const gain = audioContext.createGain();

      oscillator.type = 'sine';

      oscillator.frequency.setValueAtTime(
        880,
        audioContext.currentTime
      );

      oscillator.frequency.setValueAtTime(
        1175,
        audioContext.currentTime + 0.15
      );

      gain.gain.setValueAtTime(
        0.08,
        audioContext.currentTime
      );

      gain.gain.exponentialRampToValueAtTime(
        0.001,
        audioContext.currentTime + 0.5
      );

      oscillator.connect(gain);
      gain.connect(audioContext.destination);

      oscillator.onended = () => {
        void audioContext.close();
      };

      oscillator.start();
      oscillator.stop(audioContext.currentTime + 0.5);

    } catch (error) {

      console.warn('Son indisponible', error);
    }
  }

  @HostListener('document:click', ['$event'])
  fermerSiClicExterieur(event: MouseEvent): void {

    const zone = this.elementRef.nativeElement
      .querySelector('.notification-wrapper');

    if (zone && !zone.contains(event.target)) {

      this.fermerNotifications();
    }
  }

  @HostListener('document:keydown.escape')
  fermerAvecEscape(): void {

    this.fermerNotifications();
  }

  async deconnecter(): Promise<void> {

    this.fermerNotifications();

    await this.authService.logout();
  }
}
