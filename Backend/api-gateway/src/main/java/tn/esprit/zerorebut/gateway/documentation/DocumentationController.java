package tn.esprit.zerorebut.gateway.documentation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.reactive.ReactorLoadBalancerExchangeFilterFunction;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

/**
 * Documentation Swagger centralisée : sert la documentation de chaque microservice, trouvé par Eureka.
 * Page : http://localhost:8090/swagger-ui.html
 */
@RestController
public class DocumentationController {

    private static final int TAILLE_MAX = 4 * 1024 * 1024;

    private final WebClient webClient;
    private final List<String> services;
    private final String issuer;

    public DocumentationController(
            ReactorLoadBalancerExchangeFilterFunction repartiteur,
            @Value("${documentation.services}") List<String> services,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuer) {
        this.webClient = WebClient.builder()
                .filter(repartiteur)
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(TAILLE_MAX))
                .build();
        this.services = services;
        this.issuer = issuer;
    }

    @GetMapping("/api-docs/{service}")
    public Mono<JsonNode> documentation(@PathVariable String service) {
        if (!services.contains(service)) {
            return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Service inconnu : " + service));
        }
        return webClient.get().uri("http://" + service + "/v3/api-docs")
                .retrieve()
                .bodyToMono(ObjectNode.class)
                .timeout(Duration.ofSeconds(20)) // la première génération par springdoc est lente
                .onErrorMap(e -> new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE, "Documentation indisponible : " + service, e))
                .map(document -> AdaptateurOpenApi.adapter(document, service, issuer));
    }
}
