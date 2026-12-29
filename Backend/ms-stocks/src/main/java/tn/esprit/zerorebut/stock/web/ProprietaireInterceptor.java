package tn.esprit.zerorebut.stock.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import tn.esprit.zerorebut.stock.service.IStockService;

import java.util.Map;

/**
 * Un commerçant ne modifie que son propre stock.
 * L'identité vient des en-têtes X-User-* posés par la gateway ; leur absence signale
 * un appel interne d'un autre microservice (Feign), qui reste autorisé.
 */
@Component
@RequiredArgsConstructor
public class ProprietaireInterceptor implements HandlerInterceptor {

    private final IStockService stockService;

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
                && !utilisateur.equals(stockService.findById(Long.valueOf(id)).getIdCommercant())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé : ressource d'un autre commerçant");
        }
        return true;
    }

    public static boolean estAdmin(String roles) {
        return roles != null && roles.contains("ROLE_ADMIN");
    }
}
