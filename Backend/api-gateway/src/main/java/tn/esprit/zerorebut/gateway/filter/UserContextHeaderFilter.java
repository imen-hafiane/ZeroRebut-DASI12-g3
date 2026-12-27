package tn.esprit.zerorebut.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

/**
 * Propage l'identité de l'utilisateur authentifié (Keycloak) vers les microservices
 * via les en-têtes {@code X-User-Id}, {@code X-User-Username} et {@code X-User-Roles}.
 */
@Component
public class UserContextHeaderFilter implements GlobalFilter, Ordered {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USERNAME = "X-User-Username";
    public static final String HEADER_USER_ROLES = "X-User-Roles";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return exchange.getPrincipal()
                .filter(JwtAuthenticationToken.class::isInstance)
                .cast(JwtAuthenticationToken.class)
                .flatMap(auth -> {
                    String userId = auth.getName();
                    String username = auth.getToken().getClaimAsString("preferred_username");
                    String roles = auth.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.joining(","));

                    ServerHttpRequest mutatedRequest = stripUserHeaders(exchange.getRequest())
                            .headers(headers -> {
                                if (userId != null) {
                                    headers.add(HEADER_USER_ID, userId);
                                }
                                if (username != null) {
                                    headers.add(HEADER_USERNAME, username);
                                }
                                if (!roles.isBlank()) {
                                    headers.add(HEADER_USER_ROLES, roles);
                                }
                            })
                            .build();
                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                })
                .switchIfEmpty(Mono.defer(() -> {
                    ServerHttpRequest sanitizedRequest = stripUserHeaders(exchange.getRequest()).build();
                    return chain.filter(exchange.mutate().request(sanitizedRequest).build());
                }));
    }

    private ServerHttpRequest.Builder stripUserHeaders(ServerHttpRequest request) {
        return request.mutate().headers(headers -> {
            headers.remove(HEADER_USER_ID);
            headers.remove(HEADER_USERNAME);
            headers.remove(HEADER_USER_ROLES);
        });
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 10;
    }
}
