package tn.esprit.zerorebut.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Configuration de sécurité réactive (WebFlux) de l'API Gateway avec Keycloak (JWT).
 * Extrait les rôles depuis {@code realm_access.roles} et applique le contrôle d'accès par route.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(Customizer.withDefaults())
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers(
                                "/actuator/health",
                                "/actuator/info",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/webjars/**",
                                "/api-docs/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // MS1 · Stocks
                        .pathMatchers(HttpMethod.GET, "/api/v1/stocks/**", "/api/stocks/**", "/api/produits/**", "/api/lots/**")
                        .hasAnyRole("COMMERCANT", "ADMIN", "ASSOCIATION", "CONSOMMATEUR")
                        // reserver-offre, reserver-don et liberer sont appelés par MS2 et MS4 sans passer
                        // par la gateway : aucun droit particulier pour les clients et associations
                        .pathMatchers(HttpMethod.PUT, "/api/lots/*/bloquer")
                        .hasRole("ADMIN")
                        .pathMatchers("/api/v1/stocks/**", "/api/stocks/**", "/api/produits/**", "/api/lots/**")
                        .hasAnyRole("COMMERCANT", "ADMIN")

                        // MS2 · Offres anti-gaspillage
                        .pathMatchers(HttpMethod.GET, "/api/offres/**", "/api/paniers/**", "/api/categories/**")
                        .permitAll()
                        // Appelés par MS3 sans passer par la gateway
                        .pathMatchers(HttpMethod.PUT, "/api/offres/*/reserver", "/api/offres/*/liberer")
                        .hasRole("ADMIN")
                        .pathMatchers("/api/offres/**", "/api/paniers/**", "/api/categories/**")
                        .hasAnyRole("COMMERCANT", "ADMIN")

                        // MS3 · Réservations et commandes
                        .pathMatchers("/api/reservations/**", "/api/commandes/**", "/api/paiements/**")
                        .hasAnyRole("CONSOMMATEUR", "COMMERCANT", "ADMIN")

                        // MS4 · Dons alimentaires
                        .pathMatchers(HttpMethod.GET, "/api/dons/**")
                        .hasAnyRole("COMMERCANT", "ASSOCIATION", "ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/api/dons/*/reserver", "/api/dons/*/annuler-reservation")
                        .hasAnyRole("ASSOCIATION", "COMMERCANT", "ADMIN")
                        .pathMatchers("/api/dons/**")
                        .hasAnyRole("COMMERCANT", "ADMIN")

                        // MS5 · Collecte et récupération
                        .pathMatchers(HttpMethod.POST, "/api/creneaux", "/api/collectes/*/confirmation")
                        .hasAnyRole("COMMERCANT", "ADMIN")
                        .pathMatchers("/api/creneaux/**", "/api/collectes/**")
                        .hasAnyRole("CONSOMMATEUR", "COMMERCANT", "ASSOCIATION", "ADMIN")

                        // MS6 · Signalements
                        .pathMatchers("/api/traitements/**", "/api/signalements/*/examiner", "/api/signalements/*/traiter")
                        .hasRole("ADMIN")
                        .pathMatchers("/api/signalements/**")
                        .authenticated()

                        // MS7 · Notifications et historique
                        .pathMatchers("/api/historique/**")
                        .hasRole("ADMIN")
                        .pathMatchers("/api/notifications/**")
                        .authenticated()

                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakJwtAuthenticationConverter()))
                )
                .build();
    }

    @Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> keycloakJwtAuthenticationConverter() {
        Converter<Jwt, AbstractAuthenticationToken> delegate = jwt -> {
            Collection<GrantedAuthority> authorities = extractRealmRoles(jwt);
            return new JwtAuthenticationToken(jwt, authorities, jwt.getSubject());
        };
        return new ReactiveJwtAuthenticationConverterAdapter(delegate);
    }

    private Collection<GrantedAuthority> extractRealmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> rawRoles)) {
            return Collections.emptyList();
        }
        List<GrantedAuthority> authorities = rawRoles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .filter(role -> !role.isBlank())
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                .collect(Collectors.toList());
        return authorities;
    }
}
