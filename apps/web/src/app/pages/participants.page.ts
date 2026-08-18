import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { ApiService, Patient } from '../core/api.service';
import { SessionStore } from '../core/session.store';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-participants',
  imports: [RouterLink, ReactiveFormsModule, MatTableModule, MatButtonModule, MatFormFieldModule, MatInputModule, I18nPipe],
  templateUrl: './participants.page.html',
})
export class ParticipantsPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly fb = inject(FormBuilder);
  readonly session = inject(SessionStore);
  readonly rows = signal<Patient[]>([]);
  readonly cols = ['pseudonym', 'displayName', 'birthYear'];
  readonly form = this.fb.nonNullable.group({
    displayName: ['Participante sintético', Validators.required],
    birthYear: [1958],
    sex: ['FEMALE'],
  });

  ngOnInit(): void {
    this.reload();
  }

  create(): void {
    this.api.createPatient(this.form.getRawValue()).subscribe(() => this.reload());
  }

  private reload(): void {
    this.api.patients().subscribe((rows) => this.rows.set(rows));
  }
}
