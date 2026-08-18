import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ApiService, ImportJob } from '../core/api.service';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-imports',
  imports: [ReactiveFormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, I18nPipe],
  templateUrl: './imports.page.html',
})
export class ImportsPage {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  readonly job = signal<ImportJob | null>(null);
  readonly form = this.fb.nonNullable.group({
    format: ['CSV', Validators.required],
    sourceSystem: ['SYNTHETIC-IMPORT', Validators.required],
    payload: ['displayName,birthYear,sex\nParticipante Importado,1961,FEMALE', Validators.required],
  });

  submit(): void {
    this.api.importPayload(this.form.getRawValue()).subscribe((result) => this.job.set(result));
  }
}
