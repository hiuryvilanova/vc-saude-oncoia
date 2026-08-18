package br.vcsaude.oncoia.core.review;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import br.vcsaude.oncoia.core.shared.domain.DomainException;

class ReviewRulesTest {

    @Test
    void overrideWithoutJustificationIsRejected() {
        DomainException ex = assertThrows(
                DomainException.class, () -> ReviewRules.requireJustificationForOverride("OVERRIDE", "  "));
        assertEquals("justification-required", ex.code());
    }

    @Test
    void confirmUsesSuggestedPriority() {
        assertEquals("HIGH", ReviewRules.resolveFinalPriority("CONFIRM", "HIGH", null));
    }
}
