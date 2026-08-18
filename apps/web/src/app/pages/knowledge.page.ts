import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { ApiService, KnowledgeDocument } from '../core/api.service';
import { SessionStore } from '../core/session.store';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-knowledge',
  imports: [ReactiveFormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, MatTableModule, I18nPipe],
  templateUrl: './knowledge.page.html',
})
export class KnowledgePage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  readonly session = inject(SessionStore);
  readonly rows = signal<KnowledgeDocument[]>([]);
  readonly cols = ['title', 'status', 'indexed', 'actions'];
  readonly form = this.fb.nonNullable.group({
    title: ['Protocolo sintético complementar', Validators.required],
    corpus: ['PROTOCOL', Validators.required],
    issuer: ['Curadoria sintética OncoIA', Validators.required],
    bodyText: ['Texto sintético de protocolo de mama para o laboratório. Não é diretriz clínica real.', Validators.required],
  });

  ngOnInit(): void {
    this.reload();
  }

  create(): void {
    this.api.createKnowledge(this.form.getRawValue()).subscribe(() => this.reload());
  }

  approve(id: string): void {
    this.api.approveKnowledge(id).subscribe(() => this.reload());
  }

  private reload(): void {
    this.api.knowledgeDocuments().subscribe((rows) => this.rows.set(rows));
  }
}
