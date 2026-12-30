
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-login',
  imports: [RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {

  private readonly authService = inject(AuthService);

  message = '';
  loading = false;

  async connecter(): Promise<void> {

    this.loading = true;
    this.message = '';

    try {
      await this.authService.login();
    } catch {
      this.message = 'Connexion impossible. Veuillez réessayer.';
      this.loading = false;
    }
  }
}
