package br.vcsaude.oncoia.core.identity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthProvidersController {

    private final boolean google;
    private final boolean microsoft;

    public AuthProvidersController(
            @Value("${oncoia.idp.google-client-id:}") String googleClientId,
            @Value("${oncoia.idp.microsoft-client-id:}") String microsoftClientId) {
        this.google = !googleClientId.isBlank();
        this.microsoft = !microsoftClientId.isBlank();
    }

    @GetMapping("/providers")
    public AuthProvidersResponse providers() {
        return new AuthProvidersResponse(true, google, microsoft);
    }

    public record AuthProvidersResponse(boolean local, boolean google, boolean microsoft) {
    }
}
