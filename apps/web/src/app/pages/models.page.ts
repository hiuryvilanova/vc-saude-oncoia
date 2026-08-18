import { Component, inject, OnInit, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { ApiService, ModelRecord } from '../core/api.service';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-models',
  imports: [MatCardModule, I18nPipe],
  templateUrl: './models.page.html',
})
export class ModelsPage implements OnInit {
  private readonly api = inject(ApiService);
  readonly models = signal<ModelRecord[]>([]);

  ngOnInit(): void {
    this.api.models().subscribe((rows) => this.models.set(rows));
  }
}
