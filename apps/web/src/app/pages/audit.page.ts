import { Component, inject, OnInit, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { ApiService, AuditEvent } from '../core/api.service';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-audit',
  imports: [MatTableModule, I18nPipe],
  templateUrl: './audit.page.html',
})
export class AuditPage implements OnInit {
  private readonly api = inject(ApiService);
  readonly rows = signal<AuditEvent[]>([]);
  readonly cols = ['createdAt', 'actor', 'action', 'resourceType', 'correlationId'];

  ngOnInit(): void {
    this.api.audit().subscribe({
      next: (rows) => this.rows.set(rows),
      error: () => this.rows.set([]),
    });
  }
}
