package tn.esprit.zerorebut.gateway.documentation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Iterator;

/**
 * Adapte la documentation OpenAPI d'un microservice à la gateway :
 * les appels passent par elle, avec un jeton Keycloak.
 */
final class AdaptateurOpenApi {

    private AdaptateurOpenApi() {
    }

    static ObjectNode adapter(ObjectNode document, String service, String issuer) {
        // Le microservice annonce son adresse interne, inaccessible depuis le navigateur
        document.putArray("servers").addObject().put("url", "/").put("description", "API Gateway");

        ObjectNode info = document.withObject("/info");
        if (info.path("title").asText("OpenAPI definition").equals("OpenAPI definition")) {
            info.put("title", service);
        }
        ajouterSecurite(document, issuer);
        document.path("paths").forEach(chemin -> chemin.forEach(AdaptateurOpenApi::retirerEntetesInternes));
        return document;
    }

    private static void ajouterSecurite(ObjectNode document, String issuer) {
        ObjectNode schemas = document.withObject("/components/securitySchemes");
        ObjectNode flux = schemas.putObject("keycloak")
                .put("type", "oauth2")
                .put("description", "Connexion avec un compte ZeroRebut")
                .putObject("flows").putObject("authorizationCode")
                .put("authorizationUrl", issuer + "/protocol/openid-connect/auth")
                .put("tokenUrl", issuer + "/protocol/openid-connect/token");
        flux.putObject("scopes").put("openid", "Identité de l'utilisateur");
        schemas.putObject("jeton")
                .put("type", "http").put("scheme", "bearer").put("bearerFormat", "JWT")
                .put("description", "Coller un jeton obtenu autrement (Postman...)");

        ArrayNode exigences = document.putArray("security");
        exigences.addObject().putArray("keycloak").add("openid");
        exigences.addObject().putArray("jeton");
    }

    /** Les en-têtes X-User-* sont posés par la gateway : l'utilisateur n'a pas à les remplir. */
    private static void retirerEntetesInternes(JsonNode operation) {
        if (operation.path("parameters") instanceof ArrayNode parametres) {
            for (Iterator<JsonNode> i = parametres.elements(); i.hasNext(); ) {
                if (i.next().path("name").asText().startsWith("X-User-")) {
                    i.remove();
                }
            }
        }
    }
}
