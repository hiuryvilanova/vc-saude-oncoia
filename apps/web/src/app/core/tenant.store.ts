import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class TenantStore {
  readonly organizationId = signal<string | null>(localStorage.getItem('oncoia.org'));

  select(id: string): void {
    localStorage.setItem('oncoia.org', id);
    this.organizationId.set(id);
  }
}
