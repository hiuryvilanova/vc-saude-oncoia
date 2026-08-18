package br.vcsaude.oncoia.core.timeline;

import java.time.LocalDate;

public record ClinicalSnapshot(boolean breastLump, boolean familyHistoryBreast, Integer birads, LocalDate indexDate) {
}
