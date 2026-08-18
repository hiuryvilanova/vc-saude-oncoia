package br.vcsaude.oncoia.core.modelgov;

import java.util.List;
import java.util.UUID;

public record ModelCardResponse(
        UUID id,
        String modelKey,
        String name,
        String cancerType,
        String status,
        String disclaimer,
        List<VersionView> versions) {

    public record VersionView(String version, String outcome, String status, boolean demo, String cardPath) {
    }
}
