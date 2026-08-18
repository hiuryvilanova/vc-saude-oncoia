import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ApiService, Assessment, Patient, TimelineEvent } from '../core/api.service';
import { SessionStore } from '../core/session.store';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-participant-detail',
  imports: [ReactiveFormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule, I18nPipe],
  templateUrl: './participant-detail.page.html',
})
export class ParticipantDetailPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);
  readonly session = inject(SessionStore);
  readonly patient = signal<Patient | null>(null);
  readonly timeline = signal<TimelineEvent[]>([]);
  readonly assessments = signal<Assessment[]>([]);
  readonly symptomForm = this.fb.nonNullable.group({
    code: ['BREAST_LUMP'],
    description: ['Nódulo sintético'],
  });
  readonly factorForm = this.fb.nonNullable.group({
    code: ['FAMILY_HISTORY_BREAST'],
    description: ['Histórico familiar sintético'],
  });
  readonly reportForm = this.fb.nonNullable.group({
    modality: ['MAMMOGRAPHY'],
    birads: [4],
  });
  readonly reviewForm = this.fb.nonNullable.group({
    decision: ['CONFIRM', Validators.required],
    justification: ['Revisão humana no laboratório sintético'],
  });
  readonly decisions = ['CONFIRM', 'OVERRIDE', 'INSUFFICIENT_DATA', 'REQUEST_INFO'];

  percent(value?: number | null): string {
    if (value == null || Number.isNaN(Number(value))) {
      return '—';
    }
    return `${Math.round(Number(value) * 100)}%`;
  }

  missing(item: Assessment): string {
    return item.criticalFieldsMissing?.join(', ') || '';
  }
  readonly modelKey = this.fb.nonNullable.control('breast-research-dummy');

  ngOnInit(): void {
    this.reload();
  }

  addSymptom(): void {
    const id = this.id();
    const value = this.symptomForm.getRawValue();
    this.api.addSymptom(id, { ...value, observedOn: new Date().toISOString().slice(0, 10) }).subscribe(() => this.reload());
  }

  addFactor(): void {
    const id = this.id();
    const value = this.factorForm.getRawValue();
    this.api.addRiskFactor(id, { ...value, observedOn: new Date().toISOString().slice(0, 10) }).subscribe(() => this.reload());
  }

  addReport(): void {
    const id = this.id();
    const value = this.reportForm.getRawValue();
    this.api.addReport(id, { ...value, observedOn: new Date().toISOString().slice(0, 10) }).subscribe(() => this.reload());
  }

  assess(): void {
    this.api.requestAssessment(this.id(), this.modelKey.getRawValue()).subscribe(() => this.reload());
  }

  review(assessmentId: string): void {
    this.api.review(assessmentId, this.reviewForm.getRawValue()).subscribe(() => this.reload());
  }

  private id(): string {
    return this.route.snapshot.paramMap.get('id') ?? '';
  }

  private reload(): void {
    const id = this.id();
    this.api.patient(id).subscribe((patient) => this.patient.set(patient));
    this.api.timeline(id).subscribe((events) => this.timeline.set(events));
    this.api.assessments(id).subscribe((items) => this.assessments.set(items));
  }
}
