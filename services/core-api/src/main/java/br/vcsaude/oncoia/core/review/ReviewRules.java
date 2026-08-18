package br.vcsaude.oncoia.core.review;

import br.vcsaude.oncoia.core.shared.domain.DomainException;

public final class ReviewRules {

    private ReviewRules() {
    }

    public static void requireJustificationForOverride(String decision, String justification) {
        if ("OVERRIDE".equals(decision) && (justification == null || justification.isBlank())) {
            throw DomainException.unprocessable("justification-required", "Override exige justificativa.");
        }
    }

    public static String resolveFinalPriority(String decision, String suggestedPriority, String requestedPriority) {
        String finalPriority = "CONFIRM".equals(decision) ? suggestedPriority : requestedPriority;
        if (finalPriority == null || finalPriority.isBlank()) {
            throw DomainException.badRequest("priority-required", "Informe a prioridade final.");
        }
        return finalPriority;
    }
}
