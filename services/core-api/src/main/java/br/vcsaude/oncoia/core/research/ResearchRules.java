package br.vcsaude.oncoia.core.research;

import br.vcsaude.oncoia.core.shared.domain.DomainException;

public final class ResearchRules {

    public static final double ABSTENTION_INTERRUPT_THRESHOLD = 0.40;

    public static final String GATE_DISCLAIMER =
            "Ensaio sintético das Fases 6–7. Dados reais, CEP/CONEP, RIPD e avaliação silenciosa em fluxo assistencial permanecem bloqueados.";

    private ResearchRules() {
    }

    public static void requireSyntheticOnly(long nonSyntheticCount) {
        if (nonSyntheticCount > 0) {
            throw DomainException.unprocessable(
                    "real-data-blocked",
                    "Há registros não sintéticos. As Fases 6–7 com dado real exigem CEP/CONEP, DPO e jurídico.");
        }
    }

    public static void forbidRealDataFlag(boolean realData) {
        if (realData) {
            throw DomainException.unprocessable(
                    "real-data-blocked",
                    "Protocolo com dado real não pode ser criado neste repositório.");
        }
    }

    public static boolean shouldInterrupt(long abstained, long total) {
        if (total <= 0) {
            return false;
        }
        return ((double) abstained / (double) total) > ABSTENTION_INTERRUPT_THRESHOLD;
    }

    public static Integer medianBirthYear(java.util.List<Integer> years) {
        java.util.List<Integer> known = years.stream().filter(java.util.Objects::nonNull).sorted().toList();
        if (known.isEmpty()) {
            return null;
        }
        return known.get(known.size() / 2);
    }

    public static String temporalArm(Integer birthYear, Integer median) {
        if (birthYear == null || median == null) {
            return "UNKNOWN";
        }
        return birthYear <= median ? "EARLIER" : "LATER";
    }

    public static String siteArm(java.util.UUID id) {
        return (id.getLeastSignificantBits() & 1L) == 0 ? "SITE_A" : "SITE_B";
    }

    public static String ageBand(Integer birthYear) {
        if (birthYear == null) {
            return "UNKNOWN";
        }
        int age = java.time.Year.now().getValue() - birthYear;
        if (age < 40) {
            return "<40";
        }
        if (age < 50) {
            return "40-49";
        }
        if (age < 70) {
            return "50-69";
        }
        return "70+";
    }
}
