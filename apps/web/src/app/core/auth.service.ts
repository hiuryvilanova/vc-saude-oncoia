import { Injectable, inject } from '@angular/core';
import { AuthConfig, OAuthService } from 'angular-oauth2-oidc';
import { Router } from '@angular/router';

const authConfig: AuthConfig = {
  issuer: 'http://localhost:8081/realms/oncoia',
  clientId: 'oncoia-web',
  redirectUri: window.location.origin + '/login',
  postLogoutRedirectUri: window.location.origin + '/login',
  responseType: 'code',
  scope: 'openid profile email',
  requireHttps: false,
  showDebugInformation: false,
  disableAtHashCheck: true,
};

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly oauth = inject(OAuthService);
  private readonly router = inject(Router);
  private initialized = false;

  async init(): Promise<boolean> {
    if (!this.initialized) {
      this.oauth.configure(authConfig);
      this.oauth.setupAutomaticSilentRefresh();
      await this.oauth.loadDiscoveryDocumentAndTryLogin();
      this.initialized = true;
    }
    return this.oauth.hasValidAccessToken();
  }

  login(idp?: 'google' | 'microsoft'): void {
    if (idp) {
      this.oauth.initCodeFlow('', { kc_idp_hint: idp });
      return;
    }
    this.oauth.initCodeFlow();
  }

  logout(): void {
    this.oauth.logOut();
  }

  token(): string {
    return this.oauth.getAccessToken();
  }

  async afterLogin(): Promise<void> {
    const ok = await this.init();
    if (ok) {
      await this.router.navigateByUrl('/dashboard');
    }
  }
}
