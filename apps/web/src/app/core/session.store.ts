import { Injectable, signal } from '@angular/core';
import { Me } from './api.service';

@Injectable({ providedIn: 'root' })
export class SessionStore {
  readonly me = signal<Me | null>(null);
  readonly loadError = signal<string | null>(null);

  set(me: Me): void {
    this.me.set(me);
    this.loadError.set(null);
  }

  fail(message: string): void {
    this.loadError.set(message);
  }

  can(...roles: string[]): boolean {
    const current = this.me()?.roles ?? [];
    const normalized = current.map((role) => role.replace(/^ROLE_/, ''));
    return roles.some((role) => normalized.includes(role));
  }
}
