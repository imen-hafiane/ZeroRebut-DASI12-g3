package tn.esprit.zerorebut.signalements.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tn.esprit.zerorebut.signalements.event.EvenementSignalement.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "signalements.rabbitmq.enabled=true")
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class SignalementApiTest {

    private static final String API = "/api/signalements";
    private static final String CLIENT = "Bearer demo-client";
    private static final String AUTRE = "Bearer demo-autre";
    private static final String ADMIN = "Bearer demo-admin";
    private static final String PREUVE = """
            {"urlFichier":"https://example.org/photo.jpg","typeFichier":"image/jpeg"}
            """;
    private static final String ACCEPTER = """
            {"decision":"ACCEPTE","commentaire":"Photo vérifiée","idAdministrateur":"imposteur"}
            """;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @MockBean RabbitTemplate rabbit;

    private static HttpServer serveur;
    private static final List<String> appels = new CopyOnWriteArrayList<>();

    @DynamicPropertySource
    static void servicesExternes(DynamicPropertyRegistry registry) throws IOException {
        serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        serveur.createContext("/", e -> {
            String chemin = e.getRequestURI().getPath();
            appels.add(e.getRequestMethod() + " " + chemin);
            e.sendResponseHeaders(chemin.equals("/api/lots/99/bloquer") ? 503 : 204, -1);
            e.close();
        });
        serveur.start();
        String url = "http://127.0.0.1:" + serveur.getAddress().getPort();
        registry.add("spring.cloud.openfeign.client.config.ms-offres.url", () -> url);
        registry.add("spring.cloud.openfeign.client.config.ms-stocks.url", () -> url);
    }

    @AfterAll
    static void arreterServeur() {
        serveur.stop(0);
    }

    @Test
    void parcoursCompletAvecPreuveDecisionEtActions() throws Exception {
        long id = creer(42);
        String dossier = API + "/" + id;
        verify(rabbit).convertAndSend(eq("zerorebut.events"), eq("SignalementSoumis"), isA(SignalementSoumis.class));

        mvc.perform(put(dossier).header("Authorization", CLIENT).contentType(MediaType.APPLICATION_JSON).content("""
                {"description":"Date dépassée de deux jours","priorite":"ELEVEE"}
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.priorite").value("ELEVEE"));
        ajouterPreuve(id, CLIENT).andExpect(status().isCreated()).andExpect(jsonPath("$.idPreuve").isNumber());
        mvc.perform(put(dossier + "/examiner").header("Authorization", ADMIN))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("EN_COURS"));
        ajouterPreuve(id, CLIENT).andExpect(status().isConflict());

        long traitement = lireId(traiter(id, ADMIN, ACCEPTER)
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("RESOLU"))
                .andExpect(jsonPath("$.idAdministrateur").value("demo-admin")), "idTraitement");
        traiter(id, ADMIN, ACCEPTER).andExpect(status().isConflict());
        verify(rabbit).convertAndSend(eq("zerorebut.events"), eq("SignalementTraite"), isA(SignalementTraite.class));

        action(traitement, ADMIN, "SUSPENDRE_OFFRE", 43).andExpect(status().isConflict());
        action(traitement, ADMIN, "SUSPENDRE_OFFRE", 42).andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EXECUTEE")).andExpect(jsonPath("$.idAction").isNumber());
        verify(rabbit).convertAndSend(eq("zerorebut.events"), eq("ActionCorrectiveDemandee"),
                isA(ActionCorrectiveDemandee.class));
        action(traitement, ADMIN, "SUSPENDRE_OFFRE", 42).andExpect(status().isConflict());
        action(traitement, ADMIN, "BLOQUER_LOT", 77).andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EXECUTEE"));
        action(traitement, ADMIN, "BLOQUER_LOT", 99).andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("ECHOUEE"));
        assertThat(appels).containsExactly("PUT /api/offres/42/suspendre", "PUT /api/lots/77/bloquer",
                "PUT /api/lots/99/bloquer");

        mvc.perform(get(dossier).header("Authorization", CLIENT)).andExpect(status().isOk())
                .andExpect(jsonPath("$.preuves[0].typeFichier").value("image/jpeg"))
                .andExpect(jsonPath("$.traitements.length()").value(1))
                .andExpect(jsonPath("$.traitements[0].actions[0].statut").value("EXECUTEE"))
                .andExpect(jsonPath("$.traitements[0].actions[2].statut").value("ECHOUEE"));
    }

    @Test
    void isoleLesDossiersEtReserveLaDecisionAuxAdministrateurs() throws Exception {
        mvc.perform(get(API)).andExpect(status().isUnauthorized());
        mvc.perform(get(API).header("Authorization", "Bearer invalide")).andExpect(status().isUnauthorized());
        long id = creer(93);
        mvc.perform(get(API + "/" + id).header("Authorization", AUTRE)).andExpect(status().isForbidden());
        ajouterPreuve(id, AUTRE).andExpect(status().isForbidden());
        mvc.perform(put(API + "/" + id + "/examiner").header("Authorization", CLIENT))
                .andExpect(status().isForbidden());
        traiter(id, CLIENT, ACCEPTER).andExpect(status().isForbidden());
        action(1, CLIENT, "BLOQUER_LOT", 3).andExpect(status().isForbidden());

        String recherche = API + "?statut=SOUMIS&type=PRODUIT_PERIME&idOffre=93&priorite=MOYENNE&size=1";
        mvc.perform(get(recherche).header("Authorization", AUTRE)).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get(recherche).header("Authorization", ADMIN)).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].idSignalement").value(id))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void supprimeSeulementLesPreuvesDuBonDossier() throws Exception {
        long id = creer(11);
        long autreId = creer(12);
        long preuve = lireId(ajouterPreuve(id, CLIENT).andExpect(status().isCreated()), "idPreuve");
        mvc.perform(delete(API + "/{id}/preuves/{preuve}", autreId, preuve).header("Authorization", CLIENT))
                .andExpect(status().isNotFound());
        mvc.perform(delete(API + "/{id}/preuves/{preuve}", id, preuve).header("Authorization", CLIENT))
                .andExpect(status().isNoContent());
        mvc.perform(get(API + "/" + id).header("Authorization", CLIENT))
                .andExpect(jsonPath("$.preuves").isEmpty());
    }

    @Test
    void accepteUnPanierLieALaCollecteSansActionExterne() throws Exception {
        long id = lireId(mvc.perform(post(API).header("Authorization", CLIENT)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"type":"PANIER_NON_CONFORME","idCollecte":32,"description":"Article manquant"}
                        """)).andExpect(status().isCreated()), "idSignalement");
        long traitement = lireId(traiter(id, ADMIN, ACCEPTER).andExpect(status().isOk()), "idTraitement");
        action(traitement, ADMIN, "AUCUNE_ACTION", 7).andExpect(status().isBadRequest());
        mvc.perform(post("/api/traitements/{id}/actions", traitement).header("Authorization", ADMIN)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"typeAction":"AUCUNE_ACTION","motif":"Article remis sur place"}
                        """)).andExpect(status().isCreated()).andExpect(jsonPath("$.statut").value("EXECUTEE"));
        action(traitement, ADMIN, "BLOQUER_LOT", 8).andExpect(status().isConflict());
    }

    @Test
    void unRejetInterditTouteAction() throws Exception {
        long id = creer(18);
        long traitement = lireId(traiter(id, ADMIN, """
                {"decision":"REJETE"}
                """).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("REJETE")), "idTraitement");
        action(traitement, ADMIN, "BLOQUER_LOT", 12).andExpect(status().isConflict());
    }

    @Test
    void valideLesEntreesEtLesRessources() throws Exception {
        mvc.perform(post(API).header("Authorization", CLIENT).contentType(MediaType.APPLICATION_JSON).content("""
                {"type":"PRODUIT_ABIME","description":" "}
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.description").exists())
                .andExpect(jsonPath("$.erreurs.cibleValide").exists());
        mvc.perform(post(API + "/1/preuves").header("Authorization", CLIENT).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"urlFichier":"file:///etc/test","typeFichier":"application/pdf"}
                        """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.erreurs.urlFichier").exists())
                .andExpect(jsonPath("$.erreurs.typeFichier").exists());
        mvc.perform(get(API + "?size=0").header("Authorization", ADMIN)).andExpect(status().isBadRequest());
        mvc.perform(get(API + "?statut=INCONNU").header("Authorization", ADMIN)).andExpect(status().isBadRequest());
        traiter(90000, ADMIN, ACCEPTER).andExpect(status().isNotFound());
        action(90000, ADMIN, "SUSPENDRE_OFFRE", 5).andExpect(status().isNotFound());
        action(90000, ADMIN, "BLOQUER_LOT", 0).andExpect(status().isBadRequest());
    }

    @Test
    void exposeLeContratOpenApi() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/signalements/{id}/traiter'].put").exists())
                .andExpect(jsonPath("$.paths['/api/traitements/{id}/actions'].post").exists());
    }

    private long creer(long offre) throws Exception {
        return lireId(mvc.perform(post(API).header("Authorization", CLIENT).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"idOffre":%d,"idProduit":5,"type":"PRODUIT_PERIME","description":"Date dépassée",
                         "idUtilisateur":"imposteur"}
                        """.formatted(offre))).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andExpect(jsonPath("$.statut").value("SOUMIS"))
                .andExpect(jsonPath("$.idUtilisateur").value("demo-client")), "idSignalement");
    }

    private ResultActions ajouterPreuve(long id, String jeton) throws Exception {
        return mvc.perform(post(API + "/{id}/preuves", id).header("Authorization", jeton)
                .contentType(MediaType.APPLICATION_JSON).content(PREUVE));
    }

    private ResultActions traiter(long id, String jeton, String decision) throws Exception {
        return mvc.perform(put(API + "/{id}/traiter", id).header("Authorization", jeton)
                .contentType(MediaType.APPLICATION_JSON).content(decision));
    }

    private ResultActions action(long id, String jeton, String type, long cible) throws Exception {
        return mvc.perform(post("/api/traitements/{id}/actions", id).header("Authorization", jeton)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"typeAction":"%s","idEntiteCible":%d,"motif":"Signalement accepté"}
                        """.formatted(type, cible)));
    }

    private long lireId(ResultActions resultat, String champ) throws Exception {
        return json.readTree(resultat.andReturn().getResponse().getContentAsByteArray()).required(champ).longValue();
    }
}
