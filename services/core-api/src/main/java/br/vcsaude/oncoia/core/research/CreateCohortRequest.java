package br.vcsaude.oncoia.core.research;

public record CreateCohortRequest(Integer minBirthYear, Integer maxBirthYear, String sex) {
}
