import { KeyValuePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import {
  ApiService,
  ResearchEquity,
  ResearchGate,
  ResearchProtocol,
  ResearchQuality,
  ResearchSilentRun,
  ResearchSplit,
} from '../core/api.service';
import { I18nPipe } from '../i18n/i18n.pipe';

@Component({
  selector: 'app-research',
  imports: [MatButtonModule, MatCardModule, KeyValuePipe, I18nPipe],
  templateUrl: './research.page.html',
})
export class ResearchPage implements OnInit {
  private readonly api = inject(ApiService);
  readonly gate = signal<ResearchGate | null>(null);
  readonly protocols = signal<ResearchProtocol[]>([]);
  readonly quality = signal<ResearchQuality | null>(null);
  readonly equity = signal<ResearchEquity | null>(null);
  readonly temporal = signal<ResearchSplit | null>(null);
  readonly external = signal<ResearchSplit | null>(null);
  readonly run = signal<ResearchSilentRun | null>(null);

  ngOnInit(): void {
    this.api.researchGate().subscribe((value) => this.gate.set(value));
    this.reload();
  }

  build(protocolId: string): void {
    this.api.createResearchCohort(protocolId, {}).subscribe(() => this.reload());
  }

  freeze(cohortId: string): void {
    this.api.freezeResearchCohort(cohortId).subscribe(() => this.reload());
  }

  inspect(cohortId: string): void {
    this.api.researchQuality(cohortId).subscribe((value) => this.quality.set(value));
    this.api.researchEquity(cohortId).subscribe((value) => this.equity.set(value));
    this.api.researchTemporal(cohortId).subscribe((value) => this.temporal.set(value));
    this.api.researchExternal(cohortId).subscribe((value) => this.external.set(value));
  }

  silent(cohortId: string): void {
    this.api.runSilentEvaluation(cohortId).subscribe((value) => this.run.set(value));
  }

  percent(value?: number | null): string {
    if (value == null || Number.isNaN(Number(value))) {
      return '—';
    }
    return `${Math.round(Number(value) * 100)}%`;
  }

  private reload(): void {
    this.api.researchProtocols().subscribe((rows) => this.protocols.set(rows));
  }
}
