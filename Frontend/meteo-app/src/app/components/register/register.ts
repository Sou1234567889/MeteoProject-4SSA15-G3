
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-register',
  imports: [RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {

  private readonly authService = inject(AuthService);

  message = '';
  loading = false;

  async inscrire(): Promise<void> {

    this.loading = true;
    this.message = '';

    try {
      await this.authService.register();
    } catch {
      this.message = 'Inscription impossible. Veuillez réessayer.';
      this.loading = false;
    }
  }
}
