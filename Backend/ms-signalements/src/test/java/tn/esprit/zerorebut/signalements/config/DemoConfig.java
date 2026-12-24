package tn.esprit.zerorebut.signalements.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.util.List;
import java.util.Map;

/** Identités locales réservées au classpath de test. Le JAR livré ne contient pas cette configuration. */
@Configuration
@Profile("demo")
public class DemoConfig {

    @Bean
    JwtDecoder demoDecoder() {
        return token -> {
            String role = switch (token) {
                case "demo-admin" -> "ADMIN";
                case "demo-client", "demo-autre" -> "CONSOMMATEUR";
                default -> throw new BadJwtException("Jeton de démonstration inconnu");
            };
            return Jwt.withTokenValue(token).header("alg", "demo").subject(token)
                    .claim("realm_access", Map.of("roles", List.of(role))).build();
        };
    }
}
