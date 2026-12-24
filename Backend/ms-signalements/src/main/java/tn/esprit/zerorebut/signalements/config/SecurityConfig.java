package tn.esprit.zerorebut.signalements.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/actuator/health", "/error").permitAll()
                        .requestMatchers("/api/traitements/**", "/api/signalements/*/examiner",
                                "/api/signalements/*/traiter").hasRole("ADMIN")
                        .requestMatchers("/api/signalements/**").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(this::authentifier)))
                .build();
    }

    private JwtAuthenticationToken authentifier(Jwt jwt) {
        String id = jwt.getSubject();
        if (id == null || id.isBlank() || id.length() > 64) {
            throw new BadCredentialsException("Identifiant utilisateur invalide");
        }
        Map<String, Object> realm = jwt.getClaimAsMap("realm_access");
        boolean admin = realm != null && realm.get("roles") instanceof Collection<?> roles && roles.contains("ADMIN");
        return new JwtAuthenticationToken(jwt,
                admin ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN")) : List.of());
    }
}
