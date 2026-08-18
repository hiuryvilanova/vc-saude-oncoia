package br.vcsaude.oncoia.core.reporting;

public record DashboardResponse(
        boolean syntheticEnvironment,
        String disclaimer,
        long participants,
        long assessmentsPendingReview,
        long researchQueueEntries,
        long knowledgeDocuments,
        long ragSessions,
        String activeDemoModel) {
}
