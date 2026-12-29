package tn.esprit.zerorebut.collecte;

import tn.esprit.zerorebut.collecte.domain.CreneauCollecte;
import tn.esprit.zerorebut.collecte.domain.StatutCollecte;
import tn.esprit.zerorebut.collecte.domain.TypeCollecte;
import tn.esprit.zerorebut.collecte.repository.Collectes;
import tn.esprit.zerorebut.collecte.repository.Creneaux;
import tn.esprit.zerorebut.collecte.repository.Evenements;
import tn.esprit.zerorebut.collecte.service.CollecteService;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.*;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.*;

@SpringBootTest
@AutoConfigureMockMvc
class ParcoursTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired Evenements evenements;
    @Autowired Creneaux creneaux;
    @Autowired CollecteService service;
    @Autowired Collectes collectes;

    ResultActions poster(String url, Object corps) throws Exception {
        return mvc.perform(post(url).contentType("application/json").content(json.writeValueAsBytes(corps)));
    }
    long id(ResultActions action, String champ) throws Exception {
        return json.readTree(action.andExpect(status().isCreated()).andReturn().getResponse().getContentAsByteArray()).get(champ).longValue();
    }
    long plage() throws Exception {
        return id(poster("/api/creneaux", Map.of("dateDebut", Instant.now().minusSeconds(60),
                "dateFin", Instant.now().plusSeconds(3600), "capaciteMax", 1)), "idCreneau");
    }
    Map<String,Object> demande(long creneau, long reference, boolean don) {
        return Map.of("idCreneau", creneau, "type", don ? "DON" : "COMMANDE", don ? "idAttributionDon" : "idReservation",
                reference, "idBeneficiaire", "client-5", "idCommercant", "commercant-6");
    }
    @Test void qrLisibleRemiseUniqueEtCapacite() throws Exception {
        long creneau = plage();
        long collecte = id(poster("/api/collectes", demande(creneau, 100, false)), "idCollecte");
        poster("/api/collectes", demande(creneau, 101, true)).andExpect(status().isConflict());
        String base = "/api/collectes/" + collecte;
        byte[] png = mvc.perform(get(base + "/qrcode").accept("image/png")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        var source = new BufferedImageLuminanceSource(ImageIO.read(new ByteArrayInputStream(png)));
        String token = new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(source))).getText();
        poster(base + "/confirmation", Map.of("token","incorrect","idAgent","agent-7")).andExpect(status().isBadRequest());
        var scan = Map.of("token", token, "idAgent", "agent-7");
        poster(base + "/confirmation", scan).andExpect(status().isOk()).andExpect(jsonPath("$.statut").value("RECUPEREE"));
        poster(base + "/confirmation", scan).andExpect(status().isConflict());
        assertEquals(Set.of("CollectePlanifiee","RemiseConfirmee"), evenements.findAll().stream()
                .filter(e -> e.idCollecte.equals(collecte)).map(e -> e.nom).collect(java.util.stream.Collectors.toSet()));
    }
    @Test void donPreparationRepeteeEtAnnulation() throws Exception {
        long creneau = plage();
        long id = service.preparer(TypeCollecte.DON, 201L, "client-5", "commercant-6").id;
        assertEquals(id, service.preparer(TypeCollecte.DON, 201L, "client-5", "commercant-6").id.longValue());
        assertEquals(id, id(poster("/api/collectes", demande(creneau,201,true)), "idCollecte"));
        poster("/api/collectes/"+id+"/annulation", Map.of()).andExpect(jsonPath("$.statut").value("ANNULEE"));
        assertEquals(0, creneaux.findById(creneau).orElseThrow().placesReservees);
    }
    @Test void annulationParReferenceLibereLeCreneau() throws Exception {
        long creneau = plage();
        long id = id(poster("/api/collectes", demande(creneau,401,false)), "idCollecte");
        service.annulerParReference(TypeCollecte.COMMANDE, 401L);
        service.annulerParReference(TypeCollecte.COMMANDE, 999L); // inconnue : ignorée
        assertEquals(StatutCollecte.ANNULEE, collectes.findById(id).orElseThrow().statut);
        assertEquals(0, creneaux.findById(creneau).orElseThrow().placesReservees);
    }
    @Test void chacunNeVoitQueSesCollectes() throws Exception {
        long id = id(poster("/api/collectes", demande(plage(),501,false)), "idCollecte");
        mvc.perform(get("/api/collectes").header("X-User-Id","client-5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.idCollecte == " + id + ")]").exists());
        mvc.perform(get("/api/collectes").header("X-User-Id","intrus"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get("/api/collectes/" + id).header("X-User-Id","intrus")).andExpect(status().isForbidden());
        // Le code de retrait est réservé au bénéficiaire
        mvc.perform(get("/api/collectes/" + id + "/qrcode").accept("application/json").header("X-User-Id","commercant-6"))
                .andExpect(status().isForbidden());
    }
    @Test void creneauReserveAuxCollectesDeSonCommercant() throws Exception {
        long creneau = id(mvc.perform(post("/api/creneaux").header("X-User-Id","autre-commercant").contentType("application/json")
                .content(json.writeValueAsBytes(Map.of("dateDebut", Instant.now(), "dateFin", Instant.now().plusSeconds(3600),
                        "capaciteMax", 1)))), "idCreneau");
        poster("/api/collectes", demande(creneau,601,false)).andExpect(status().isConflict());
    }
    @Test void retraitExpire() throws Exception {
        long creneau = plage();
        long collecte = id(poster("/api/collectes",demande(creneau,301,false)), "idCollecte");
        CreneauCollecte c = creneaux.findById(creneau).orElseThrow();
        c.dateFin = Instant.now().minusSeconds(1);
        creneaux.save(c);
        service.cloreCreneaux();
        assertEquals(StatutCollecte.NON_RECUPEREE, collectes.findById(collecte).orElseThrow().statut);
        mvc.perform(get("/api/collectes/"+collecte+"/qrcode").accept("application/json")).andExpect(status().isConflict());
    }
}
