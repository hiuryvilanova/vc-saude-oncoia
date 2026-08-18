package br.vcsaude.oncoia.core.research;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import br.vcsaude.oncoia.core.shared.domain.DomainException;

class ResearchRulesTest {

    @Test
    void refusesNonSyntheticRecords() {
        DomainException ex = assertThrows(DomainException.class, () -> ResearchRules.requireSyntheticOnly(1));
        assertEquals("real-data-blocked", ex.code());
    }

    @Test
    void acceptsSyntheticOnly() {
        ResearchRules.requireSyntheticOnly(0);
    }

    @Test
    void refusesRealDataFlag() {
        DomainException ex = assertThrows(DomainException.class, () -> ResearchRules.forbidRealDataFlag(true));
        assertEquals("real-data-blocked", ex.code());
    }

    @Test
    void interruptsWhenAbstentionExceedsThreshold() {
        assertTrue(ResearchRules.shouldInterrupt(5, 10));
        assertFalse(ResearchRules.shouldInterrupt(2, 10));
        assertFalse(ResearchRules.shouldInterrupt(0, 0));
    }

    @Test
    void ageBandIsDescriptive() {
        assertEquals("UNKNOWN", ResearchRules.ageBand(null));
        assertEquals("50-69", ResearchRules.ageBand(1960));
    }

    @Test
    void temporalAndSiteArmsAreDescriptive() {
        assertEquals(1960, ResearchRules.medianBirthYear(java.util.List.of(1950, 1960, 1970)));
        assertEquals("EARLIER", ResearchRules.temporalArm(1950, 1960));
        assertEquals("LATER", ResearchRules.temporalArm(1970, 1960));
        assertEquals("UNKNOWN", ResearchRules.temporalArm(null, 1960));
        assertEquals("SITE_A", ResearchRules.siteArm(java.util.UUID.fromString("00000000-0000-0000-0000-000000000000")));
        assertEquals("SITE_B", ResearchRules.siteArm(java.util.UUID.fromString("00000000-0000-0000-0000-000000000001")));
    }
}
