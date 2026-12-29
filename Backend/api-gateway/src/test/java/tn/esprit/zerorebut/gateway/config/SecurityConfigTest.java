package tn.esprit.zerorebut.gateway.config;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class SecurityConfigTest {

    private static HttpServer backendStub;
    private static int backendPort;

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private SecurityConfig securityConfig;

    @MockBean
    private ReactiveJwtDecoder jwtDecoder;

    @BeforeAll
    static void startStubBackend() throws IOException {
        backendStub = HttpServer.create(new InetSocketAddress(0), 0);
        backendStub.createContext("/", exchange -> {
            String userId = exchange.getRequestHeaders().getFirst("X-User-Id");
            String username = exchange.getRequestHeaders().getFirst("X-User-Username");
            String roles = exchange.getRequestHeaders().getFirst("X-User-Roles");
            String body = String.format("{\"userId\":\"%s\",\"username\":\"%s\",\"roles\":\"%s\"}",
                    userId == null ? "" : userId,
                    username == null ? "" : username,
                    roles == null ? "" : roles);
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        backendStub.start();
        backendPort = backendStub.getAddress().getPort();
    }

    @AfterAll
    static void stopStubBackend() {
        if (backendStub != null) {
            backendStub.stop(0);
        }
    }

    @DynamicPropertySource
    static void configureGatewayRoutes(DynamicPropertyRegistry registry) {
        String uri = "http://localhost:" + backendPort;
        registry.add("spring.cloud.discovery.client.simple.instances.ms-stocks[0].uri", () -> uri);
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> "http://localhost:8180/realms/foodsave");
        registry.add("spring.cloud.gateway.routes[0].id", () -> "ms-stocks");
        registry.add("spring.cloud.gateway.routes[0].uri", () -> uri);
        registry.add("spring.cloud.gateway.routes[0].predicates[0]", () -> "Path=/api/v1/stocks/**,/api/stocks/**,/api/produits/**,/api/lots/**");
        registry.add("spring.cloud.gateway.routes[1].id", () -> "ms-offres");
        registry.add("spring.cloud.gateway.routes[1].uri", () -> uri);
        registry.add("spring.cloud.gateway.routes[1].predicates[0]", () -> "Path=/api/offres/**,/api/paniers/**,/api/categories/**");
        registry.add("spring.cloud.gateway.routes[2].id", () -> "ms-signalements");
        registry.add("spring.cloud.gateway.routes[2].uri", () -> uri);
        registry.add("spring.cloud.gateway.routes[2].predicates[0]", () -> "Path=/api/signalements/**,/api/traitements/**");
        registry.add("spring.cloud.gateway.routes[4].id", () -> "ms-dons");
        registry.add("spring.cloud.gateway.routes[4].uri", () -> uri);
        registry.add("spring.cloud.gateway.routes[4].predicates[0]", () -> "Path=/api/dons/**");
        registry.add("spring.cloud.gateway.routes[3].id", () -> "ms-reservations");
        registry.add("spring.cloud.gateway.routes[3].uri", () -> uri);
        registry.add("spring.cloud.gateway.routes[3].predicates[0]", () -> "Path=/api/reservations/**,/api/commandes/**,/api/paiements/**");
    }

    private Jwt buildJwt(String subject, String username, List<String> roles) {
        return Jwt.withTokenValue("token-" + subject)
                .header("alg", "RS256")
                .subject(subject)
                .claim("preferred_username", username)
                .claim("realm_access", Map.of("roles", roles))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
    }

    @Test
    @DisplayName("Convertisseur JWT extrait les rôles Keycloak realm_access.roles")
    void shouldExtractRealmRolesFromJwt() {
        Jwt jwt = buildJwt("sub-123", "nour", List.of("COMMERCANT", "ADMIN"));
        AbstractAuthenticationToken auth = securityConfig.keycloakJwtAuthenticationConverter().convert(jwt).block();

        assertThat(auth).isNotNull();
        assertThat(auth.getName()).isEqualTo("sub-123");
        Set<String> authorities = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
        assertThat(authorities).containsExactlyInAnyOrder("ROLE_COMMERCANT", "ROLE_ADMIN");
    }

    @Test
    @DisplayName("GET /actuator/health et GET /api/offres sont accessibles sans jeton")
    void shouldPermitPublicEndpoints() {
        webTestClient.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();

        webTestClient.get().uri("/api/offres")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("GET /api/offres anonyme supprime les en-têtes X-User-* usurpés par le client")
    void shouldStripSpoofedUserHeadersOnAnonymousRequest() {
        webTestClient.get().uri("/api/offres")
                .header("X-User-Id", "fake-admin-id")
                .header("X-User-Username", "fake-admin")
                .header("X-User-Roles", "ROLE_ADMIN")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("")
                .jsonPath("$.username").isEqualTo("")
                .jsonPath("$.roles").isEqualTo("");
    }

    @Test
    @DisplayName("GET /api/v1/stocks sans jeton retourne 401 Unauthorized")
    void shouldRejectUnauthenticatedStockRequest() {
        webTestClient.get().uri("/api/v1/stocks")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    @DisplayName("POST /api/v1/stocks autorisé pour COMMERCANT et propage X-User-*")
    void shouldAllowCommercantToCreateStockAndPropagateHeaders() {
        Jwt jwt = buildJwt("kc-commercant-1", "commercant", List.of("COMMERCANT"));
        when(jwtDecoder.decode("commercant-token")).thenReturn(Mono.just(jwt));

        webTestClient.post().uri("/api/v1/stocks")
                .headers(headers -> headers.setBearerAuth("commercant-token"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("kc-commercant-1")
                .jsonPath("$.username").isEqualTo("commercant")
                .jsonPath("$.roles").isEqualTo("ROLE_COMMERCANT");
    }

    @Test
    @DisplayName("POST /api/v1/stocks refusé (403 Forbidden) pour CONSOMMATEUR")
    void shouldForbidConsommateurFromCreatingStock() {
        Jwt jwt = buildJwt("kc-client-1", "consommateur", List.of("CONSOMMATEUR"));
        when(jwtDecoder.decode("client-token")).thenReturn(Mono.just(jwt));

        webTestClient.post().uri("/api/v1/stocks")
                .headers(headers -> headers.setBearerAuth("client-token"))
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    @DisplayName("Routes d'administration /api/traitements/** réservées à ADMIN")
    void shouldRestrictTraitementsToAdmin() {
        Jwt clientJwt = buildJwt("kc-client-1", "consommateur", List.of("CONSOMMATEUR"));
        Jwt adminJwt = buildJwt("kc-admin-1", "admin", List.of("ADMIN"));
        when(jwtDecoder.decode("client-token")).thenReturn(Mono.just(clientJwt));
        when(jwtDecoder.decode("admin-token")).thenReturn(Mono.just(adminJwt));

        webTestClient.post().uri("/api/traitements/1/actions")
                .headers(headers -> headers.setBearerAuth("client-token"))
                .exchange()
                .expectStatus().isForbidden();

        webTestClient.post().uri("/api/traitements/1/actions")
                .headers(headers -> headers.setBearerAuth("admin-token"))
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("CONSOMMATEUR ne peut modifier ni le stock ni la quantité d'une offre")
    void shouldForbidConsommateurFromChangingQuantities() {
        Jwt jwt = buildJwt("kc-client-1", "consommateur", List.of("CONSOMMATEUR"));
        when(jwtDecoder.decode("client-token")).thenReturn(Mono.just(jwt));

        for (String uri : List.of("/api/v1/stocks/1/liberer", "/api/v1/stocks/1/reserver-don", "/api/stocks/1/liberer")) {
            webTestClient.post().uri(uri)
                    .headers(headers -> headers.setBearerAuth("client-token"))
                    .exchange()
                    .expectStatus().isForbidden();
        }
        webTestClient.put().uri("/api/offres/1/liberer")
                .headers(headers -> headers.setBearerAuth("client-token"))
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    @DisplayName("/api/paiements est routé vers ms-reservations")
    void shouldRoutePaiements() {
        Jwt jwt = buildJwt("kc-client-1", "consommateur", List.of("CONSOMMATEUR"));
        when(jwtDecoder.decode("client-token")).thenReturn(Mono.just(jwt));

        webTestClient.get().uri("/api/paiements")
                .headers(headers -> headers.setBearerAuth("client-token"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.userId").isEqualTo("kc-client-1");
    }

    @Test
    @DisplayName("ASSOCIATION peut réserver un don mais pas en créer")
    void shouldAllowAssociationToReserveDon() {
        Jwt jwt = buildJwt("kc-asso-1", "association", List.of("ASSOCIATION"));
        when(jwtDecoder.decode("asso-token")).thenReturn(Mono.just(jwt));

        webTestClient.put().uri("/api/dons/1/reserver")
                .headers(headers -> headers.setBearerAuth("asso-token"))
                .exchange()
                .expectStatus().isOk();

        webTestClient.post().uri("/api/dons")
                .headers(headers -> headers.setBearerAuth("asso-token"))
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    @DisplayName("Swagger centralisé : page et documentation accessibles sans jeton")
    void shouldServeCentralizedDocumentation() {
        webTestClient.get().uri("/swagger-ui.html")
                .exchange()
                .expectStatus().is3xxRedirection();

        webTestClient.get().uri("/api-docs/ms-stocks")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.servers[0].url").isEqualTo("/")
                .jsonPath("$.components.securitySchemes.keycloak.type").isEqualTo("oauth2");
    }

    @Test
    @DisplayName("Documentation : 404 pour un service inconnu, 503 pour un service arrêté")
    void shouldReportMissingDocumentation() {
        webTestClient.get().uri("/api-docs/inconnu").exchange().expectStatus().isNotFound();
        webTestClient.get().uri("/api-docs/ms-absent").exchange().expectStatus().isEqualTo(503);
    }
}
