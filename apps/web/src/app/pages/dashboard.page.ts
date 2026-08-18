import { Component, inject, OnInit, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { ApiService } from '../core/api.service';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-dashboard',
  imports: [MatCardModule, I18nPipe],
  templateUrl: './dashboard.page.html',
})
export class DashboardPage implements OnInit {
  private readonly api = inject(ApiService);
  readonly data = signal<Record<string, unknown> | null>(null);

  ngOnInit(): void {
    this.api.dashboard().subscribe((value) => this.data.set(value));
  }
}
