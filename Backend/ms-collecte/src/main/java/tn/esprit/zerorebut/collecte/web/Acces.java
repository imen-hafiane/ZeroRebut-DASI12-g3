package tn.esprit.zerorebut.collecte.web;

import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Contrôle d'accès par les en-têtes X-User-* que la gateway pose après avoir vérifié le jeton Keycloak.
 * Sans en-tête, l'appel ne vient pas de la gateway (test local) : il est accepté.
 */
final class Acces {
    static final String UTILISATEUR = "X-User-Id";
    static final String ROLES = "X-User-Roles";

    private Acces() {}

    static boolean estAdmin(String roles) { return roles.contains("ROLE_ADMIN"); }

    static String exiger(String utilisateur) {
        if (utilisateur == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Passer par la gateway");
        return utilisateur;
    }

    static void verifier(String utilisateur, String roles, String... autorises) {
        if (utilisateur != null && !estAdmin(roles) && !Arrays.asList(autorises).contains(utilisateur))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette collecte ne vous concerne pas");
    }
}
