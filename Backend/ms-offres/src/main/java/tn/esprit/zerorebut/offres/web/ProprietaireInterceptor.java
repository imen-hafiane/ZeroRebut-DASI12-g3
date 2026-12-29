package tn.esprit.zerorebut.offres.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import tn.esprit.zerorebut.offres.service.OffreService;

import java.util.Map;

/**
 * Un commerçant ne modifie que ses propres offres.
 * L'identité vient des en-têtes X-User-* posés par la gateway ; leur absence signale
 * un appel interne d'un autre microservice (Feign), qui reste autorisé.
 */
@Component
@RequiredArgsConstructor
public class ProprietaireInterceptor implements HandlerInterceptor {

    /**
     * Résolu à la première requête : OffreService dépend d'un client Feign, qui a lui-même besoin
     * de la configuration MVC. L'injecter directement ici créerait un cycle au démarrage.
     */
    private final ObjectProvider<OffreService> offreService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String utilisateur = request.getHeader("X-User-Id");
        if (utilisateur == null || HttpMethod.GET.matches(request.getMethod())
                || estAdmin(request.getHeader("X-User-Roles"))) {
            return true;
        }
        Object variables = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (variables instanceof Map<?, ?> chemin && chemin.get("id") instanceof String id
                && id.matches("\\d{1,18}")
                && !utilisateur.equals(offreService.getObject().obtenir(Long.valueOf(id)).idCommercant())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé : ressource d'un autre commerçant");
        }
        return true;
    }

    public static boolean estAdmin(String roles) {
        return roles != null && roles.contains("ROLE_ADMIN");
    }
}
