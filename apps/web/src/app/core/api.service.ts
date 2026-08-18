import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  authProviders() {
    return this.http.get<AuthProviders>('/api/v1/auth/providers');
  }

  me() {
    return this.http.get<Me>('/api/v1/me');
  }

  selectOrganization(organizationId: string) {
    return this.http.post('/api/v1/me/select-organization', { organizationId });
  }

  dashboard() {
    return this.http.get<Record<string, unknown>>('/api/v1/dashboard');
  }

  patients() {
    return this.http.get<Patient[]>('/api/v1/patients');
  }

  createPatient(body: { displayName: string; birthYear?: number; sex?: string }) {
    return this.http.post<Patient>('/api/v1/patients', body);
  }

  patient(id: string) {
    return this.http.get<Patient>(`/api/v1/patients/${id}`);
  }

  timeline(id: string) {
    return this.http.get<TimelineEvent[]>(`/api/v1/patients/${id}/timeline`);
  }

  addSymptom(id: string, body: { code: string; description: string; observedOn: string }) {
    return this.http.post(`/api/v1/patients/${id}/symptoms`, body);
  }

  addRiskFactor(id: string, body: { code: string; description: string; observedOn: string }) {
    return this.http.post(`/api/v1/patients/${id}/risk-factors`, body);
  }

  addReport(id: string, body: { modality: string; birads?: number; summary?: string; observedOn: string }) {
    return this.http.post(`/api/v1/patients/${id}/diagnostic-reports`, body);
  }

  requestAssessment(id: string, modelKey = 'breast-research-dummy') {
    const params = modelKey ? `?modelKey=${encodeURIComponent(modelKey)}` : '';
    return this.http.post<Assessment>(`/api/v1/patients/${id}/risk-assessments${params}`, {});
  }

  assessments(id: string) {
    return this.http.get<Assessment[]>(`/api/v1/patients/${id}/risk-assessments`);
  }

  review(id: string, body: { decision: string; justification?: string; finalPriority?: string }) {
    return this.http.post<Assessment>(`/api/v1/risk-assessments/${id}/reviews`, body);
  }

  queues() {
    return this.http.get<Queue[]>(`/api/v1/queues`);
  }

  queueEntries(id: string) {
    return this.http.get<QueueEntry[]>(`/api/v1/queues/${id}/entries`);
  }

  audit() {
    return this.http.get<AuditEvent[]>('/api/v1/audit-events');
  }

  knowledgeDocuments() {
    return this.http.get<KnowledgeDocument[]>('/api/v1/knowledge-documents');
  }

  createKnowledge(body: { title: string; corpus: string; issuer: string; bodyText: string }) {
    return this.http.post<KnowledgeDocument>('/api/v1/knowledge-documents', body);
  }

  approveKnowledge(id: string) {
    return this.http.post<KnowledgeDocument>(`/api/v1/knowledge-documents/${id}/approve`, {});
  }

  ragQuery(question: string) {
    return this.http.post<RagAnswer>('/api/v1/rag/query', { question });
  }

  importPayload(body: { format: string; sourceSystem: string; payload: string }) {
    return this.http.post<ImportJob>('/api/v1/imports', body);
  }

  models() {
    return this.http.get<ModelRecord[]>('/api/v1/models');
  }

  researchGate() {
    return this.http.get<ResearchGate>('/api/v1/research/gate');
  }

  researchProtocols() {
    return this.http.get<ResearchProtocol[]>('/api/v1/research/protocols');
  }

  createResearchCohort(protocolId: string, body: { minBirthYear?: number; maxBirthYear?: number; sex?: string }) {
    return this.http.post<ResearchCohort>(`/api/v1/research/protocols/${protocolId}/cohorts`, body);
  }

  freezeResearchCohort(id: string) {
    return this.http.post<ResearchCohort>(`/api/v1/research/cohorts/${id}/freeze`, {});
  }

  researchQuality(id: string) {
    return this.http.get<ResearchQuality>(`/api/v1/research/cohorts/${id}/quality`);
  }

  researchEquity(id: string) {
    return this.http.get<ResearchEquity>(`/api/v1/research/cohorts/${id}/equity`);
  }

  researchTemporal(id: string) {
    return this.http.get<ResearchSplit>(`/api/v1/research/cohorts/${id}/temporal`);
  }

  researchExternal(id: string) {
    return this.http.get<ResearchSplit>(`/api/v1/research/cohorts/${id}/external`);
  }

  runSilentEvaluation(id: string) {
    return this.http.post<ResearchSilentRun>(`/api/v1/research/cohorts/${id}/silent-evaluations`, {});
  }
}

export interface AuthProviders {
  local: boolean;
  google: boolean;
  microsoft: boolean;
}

export interface Me {
  subject: string;
  username: string;
  roles: string[];
  selectedOrganizationId: string | null;
  organizations: { id: string; name: string; slug: string }[];
}

export interface Patient {
  id: string;
  pseudonym: string;
  displayName: string;
  birthYear?: number;
  sex?: string;
  synthetic: boolean;
  disclaimer: string;
}

export interface TimelineEvent {
  id: string;
  eventType: string;
  eventDate: string;
  title: string;
  detail?: string;
}

export interface Assessment {
  id: string;
  status: string;
  modelVersion: string;
  completeness?: number;
  criticalFieldsMissing: string[];
  abstentionReason?: string;
  suggestedPriority?: string;
  finalPriority?: string;
  clinicalDisclaimer: string;
  demoDisclaimer: string;
  prediction?: {
    score?: number;
    delayRiskScore?: number;
    riskBand?: string;
    confidence?: number;
    outOfDistribution: boolean;
  };
  factors: { name: string; direction: string; importance: number; displayValue: string }[];
}

export interface Queue {
  id: string;
  name: string;
  cancerType: string;
}

export interface QueueEntry {
  id: string;
  patientId: string;
  assessmentId: string;
  suggestedPriority: string;
  finalPriority: string;
  status: string;
  enteredAt: string;
}

export interface AuditEvent {
  id: string;
  actor: string;
  action: string;
  resourceType: string;
  result: string;
  correlationId?: string;
  createdAt: string;
}

export interface KnowledgeDocument {
  id: string;
  title: string;
  corpus: string;
  status: string;
  versionStatus: string;
  indexed: boolean;
  synthetic: boolean;
}

export interface RagAnswer {
  id: string;
  status: string;
  answer: string;
  blockedReason?: string;
  modelKey: string;
  modelVersion: string;
  disclaimer: string;
  citations: {
    chunkId: string;
    documentTitle: string;
    versionLabel: string;
    issuer: string;
    snippet: string;
    score: number;
  }[];
}

export interface ImportJob {
  id: string;
  status: string;
  acceptedCount: number;
  rejectedCount: number;
  disclaimer: string;
}

export interface ModelRecord {
  id: string;
  modelKey: string;
  name: string;
  cancerType: string;
  status: string;
  disclaimer: string;
  versions: { version: string; outcome: string; status: string; demo: boolean; cardPath?: string }[];
}

export interface ResearchGate {
  realDataAllowed: boolean;
  silentCareFlowAllowed: boolean;
  syntheticRehearsalAllowed: boolean;
  blockers: string[];
  disclaimer: string;
}

export interface ResearchProtocol {
  id: string;
  title: string;
  cancerType: string;
  versionLabel: string;
  inclusionNote: string;
  status: string;
  realData: boolean;
  synthetic: boolean;
  disclaimer: string;
  cohorts: ResearchCohort[];
}

export interface ResearchCohort {
  id: string;
  status: string;
  memberCount: number;
  minBirthYear?: number;
  maxBirthYear?: number;
  sex?: string;
  frozenAt?: string;
  synthetic: boolean;
}

export interface ResearchQuality {
  cohortId: string;
  members: number;
  missingBirthYear: number;
  missingSex: number;
  completeness: number;
  syntheticOnly: boolean;
  disclaimer: string;
}

export interface ResearchEquity {
  cohortId: string;
  bySex: Record<string, number>;
  byAgeBand: Record<string, number>;
  disclaimer: string;
}

export interface ResearchSplit {
  cohortId: string;
  medianBirthYear?: number;
  arms?: { name: string; members: number; missingBirthYear: number; missingSex: number }[];
  sites?: { name: string; members: number; missingBirthYear: number; missingSex: number }[];
  disclaimer: string;
}

export interface ResearchSilentRun {
  id: string;
  status: string;
  visibleToCare: boolean;
  predictionCount: number;
  abstainedCount: number;
  interruptionReason?: string;
  disclaimer: string;
}
