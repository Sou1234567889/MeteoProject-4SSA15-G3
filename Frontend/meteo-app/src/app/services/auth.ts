
import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly keycloak = new Keycloak({
    url: 'http://localhost:8090',
    realm: 'MeteoProject',
    clientId: 'meteo-frontend'
  });

  async init(): Promise<boolean> {
    return this.keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false
    });
  }

  login(): Promise<void> {
    return this.keycloak.login({
      redirectUri: window.location.origin + '/dashboard'
    });
  }

  register(): Promise<void> {
    return this.keycloak.register({
      redirectUri: window.location.origin + '/dashboard'
    });
  }

  logout(): Promise<void> {
    return this.keycloak.logout({
      redirectUri: window.location.origin + '/'
    });
  }

  isAuthenticated(): boolean {
    return this.keycloak.authenticated === true;
  }

  getToken(): string | undefined {
    return this.keycloak.token;
  }

  async refreshToken(): Promise<boolean> {
    return this.keycloak.updateToken(30);
  }

  getUsername(): string {
    return this.keycloak.tokenParsed?.['preferred_username'] ?? '';
  }

  getEmail(): string {
    return this.keycloak.tokenParsed?.['email'] ?? '';
  }

  getRoles(): string[] {
    return this.keycloak.realmAccess?.roles ?? [];
  }

  hasRole(role: string): boolean {
    return this.keycloak.hasRealmRole(role);
  }

  isAdmin(): boolean {
    return this.hasRole('ADMIN');
  }

  isUser(): boolean {
    return this.hasRole('USER');
  }
}
