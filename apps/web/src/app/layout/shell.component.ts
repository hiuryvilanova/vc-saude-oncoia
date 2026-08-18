import { Component, inject, OnInit } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { filter } from 'rxjs';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { NoticeStore } from '../core/notice.store';
import { SessionStore } from '../core/session.store';
import { TenantStore } from '../core/tenant.store';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatButtonModule, MatSelectModule, MatFormFieldModule, I18nPipe],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss',
})
export class ShellComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);
  readonly tenant = inject(TenantStore);
  readonly session = inject(SessionStore);
  readonly notices = inject(NoticeStore);

  ngOnInit(): void {
    this.router.events.pipe(filter((event) => event instanceof NavigationEnd)).subscribe(() => this.notices.clear());
    this.loadSession();
  }

  can(...roles: string[]): boolean {
    return this.session.can(...roles);
  }

  onOrg(id: string): void {
    this.tenant.select(id);
    this.api.selectOrganization(id).subscribe(() => window.location.reload());
  }

  private loadSession(): void {
    this.api.me().subscribe({
      next: (me) => {
        this.session.set(me);
        const selected = me.selectedOrganizationId ?? me.organizations[0]?.id;
        if (selected) {
          this.tenant.select(selected);
        }
      },
      error: () => this.session.fail('Não foi possível carregar a sessão. Saia e entre de novo.'),
    });
  }
}
