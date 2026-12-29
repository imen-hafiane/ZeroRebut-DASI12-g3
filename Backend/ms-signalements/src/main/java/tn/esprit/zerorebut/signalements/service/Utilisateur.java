package tn.esprit.zerorebut.signalements.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public record Utilisateur(String id, boolean administrateur) {

    public static Utilisateur depuis(Authentication auth) {
        return new Utilisateur(auth.getName(), auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN")));
    }

    public void verifierAuteur(String idAuteur) {
        if (!id.equals(idAuteur)) {
            throw new AccessDeniedException("Opération réservée à l'auteur du signalement");
        }
    }
}
