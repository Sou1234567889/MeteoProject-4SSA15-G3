import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {

  nomUtilisateur = '';
  email = '';
  password = '';
  confirmation = '';
  message = '';

  inscrire(): void {

    if (this.password !== this.confirmation) {
      this.message = 'Les mots de passe ne correspondent pas.';
      return;
    }

    this.message = "Service d'inscription non connecté.";
  }
}