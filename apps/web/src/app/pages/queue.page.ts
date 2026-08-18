import { Component, inject, OnInit, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { ApiService, QueueEntry } from '../core/api.service';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-queue',
  imports: [MatTableModule, I18nPipe],
  templateUrl: './queue.page.html',
})
export class QueuePage implements OnInit {
  private readonly api = inject(ApiService);
  readonly rows = signal<QueueEntry[]>([]);
  readonly cols = ['patientId', 'suggestedPriority', 'finalPriority', 'enteredAt'];

  ngOnInit(): void {
    this.api.queues().subscribe((queues) => {
      const first = queues[0];
      if (first) {
        this.api.queueEntries(first.id).subscribe((rows) => this.rows.set(rows));
      }
    });
  }
}
