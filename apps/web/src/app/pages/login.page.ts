import { Component, inject, OnInit, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { ApiService, AuthProviders } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-login',
  imports: [MatButtonModule, I18nPipe],
  templateUrl: './login.page.html',
  styleUrl: './login.page.scss',
})
export class LoginPage implements OnInit {
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);
  readonly providers = signal<AuthProviders>({ local: true, google: false, microsoft: false });

  constructor() {
    void this.auth.afterLogin();
  }

  ngOnInit(): void {
    this.api.authProviders().subscribe({
      next: (value) => this.providers.set(value),
      error: () => this.providers.set({ local: true, google: false, microsoft: false }),
    });
  }
}
