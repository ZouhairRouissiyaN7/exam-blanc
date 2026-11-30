import { Injectable, inject } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = inject(Keycloak);

  readonly authenticated = this.keycloak.authenticated ?? false;
  readonly username = (this.keycloak.tokenParsed?.['preferred_username'] as string | undefined) ?? '';
  readonly isAdmin = this.keycloak.hasRealmRole('ADMIN');

  login(): Promise<void> {
    return this.keycloak.login({ redirectUri: window.location.origin });
  }

  logout(): Promise<void> {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }

  async accessToken(): Promise<string | undefined> {
    await this.keycloak.updateToken(30);
    return this.keycloak.token;
  }
}
