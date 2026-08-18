import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ApiService, RagAnswer } from '../core/api.service';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-rag',
  imports: [ReactiveFormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, I18nPipe],
  templateUrl: './rag.page.html',
})
export class RagPage {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  readonly answer = signal<RagAnswer | null>(null);
  readonly form = this.fb.nonNullable.group({
    question: ['Quando o laboratório sugere revisão humana prioritária para nódulo mamário?', Validators.required],
  });

  ask(): void {
    this.api.ragQuery(this.form.getRawValue().question).subscribe((result) => this.answer.set(result));
  }
}
