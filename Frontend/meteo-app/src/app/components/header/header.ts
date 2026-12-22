import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-header',
  imports: [FormsModule, RouterLink],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class Header {

  recherche = '';

  constructor(private router: Router) {}

  rechercher(): void {
    if (this.recherche.trim()) {
      this.router.navigate(['/localisation'], {
        queryParams: { recherche: this.recherche.trim() }
      });
    }
  }
}