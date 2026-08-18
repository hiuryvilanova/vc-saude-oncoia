import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class NoticeStore {
  readonly error = signal<string | null>(null);

  show(message: string): void {
    this.error.set(message);
  }

  clear(): void {
    this.error.set(null);
  }
}
