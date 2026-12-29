package tn.esprit.zerorebut.offres.service;

import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.zerorebut.offres.client.StockClient;
import tn.esprit.zerorebut.offres.domain.*;
import tn.esprit.zerorebut.offres.exception.RegleMetierException;
import tn.esprit.zerorebut.offres.exception.ServiceIndisponibleException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Tests de l'appel MS2 -> MS1 avec un StockClient simulé. */
@ExtendWith(MockitoExtension.class)
class StockReservationServiceTest {

    @Mock
    private StockClient stockClient;
    @InjectMocks
    private StockReservationService service;

    /** 5 paniers contenant chacun 3 x produit 10 et 2 x produit 20. */
    private Offre offre() {
        Panier panier = Panier.builder().nom("Panier").quantite(5)
                .categorie(Categorie.builder().idCategorie(1L).nom("Boulangerie").build()).build();
        panier.ajouterLigne(LignePanier.builder().idProduit(10L).quantite(3).build());
        panier.ajouterLigne(LignePanier.builder().idProduit(20L).quantite(2).build());
        return Offre.builder().idOffre(7L).idCommercant("c1").titre("Panier surprise")
                .prixInitial(new BigDecimal("12")).prixReduit(new BigDecimal("4"))
                .dateExpiration(LocalDateTime.now().plusDays(1)).panier(panier).build();
    }

    private FeignException erreurHttp(int status) {
        Request request = Request.create(Request.HttpMethod.POST, "/api/v1/stocks", Map.of(), null,
                StandardCharsets.UTF_8, null);
        return FeignException.errorStatus("reserverPourOffre",
                feign.Response.builder().status(status).reason("erreur").request(request).headers(Map.of()).build());
    }

    @Test
    @DisplayName("Réserve quantité par panier x nombre de paniers pour chaque ligne")
    void reserve_toutesLesLignes() {
        service.reserverProduits(offre());

        verify(stockClient).reserverPourOffre(eq(10L), argThat(r -> r.quantite() == 15.0));
        verify(stockClient).reserverPourOffre(eq(20L), argThat(r -> r.quantite() == 10.0));
    }

    @Test
    @DisplayName("Stock insuffisant sur la 2e ligne : la 1re est libérée (compensation)")
    void compensation() {
        // Le produit 10 est réservé, le produit 20 échoue (stock insuffisant)
        when(stockClient.reserverPourOffre(anyLong(), any())).thenAnswer(inv -> {
            if (inv.<Long>getArgument(0) == 20L) {
                throw erreurHttp(400);
            }
            return null;
        });

        assertThatThrownBy(() -> service.reserverProduits(offre()))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("Stock insuffisant");
        verify(stockClient).liberer(eq(10L), eq(15.0), anyString());
    }

    @Test
    @DisplayName("MS1 en panne -> ServiceIndisponibleException (503)")
    void ms1Indisponible() {
        when(stockClient.reserverPourOffre(anyLong(), any())).thenThrow(erreurHttp(500));

        assertThatThrownBy(() -> service.reserverProduits(offre()))
                .isInstanceOf(ServiceIndisponibleException.class);
    }

    @Test
    @DisplayName("Désactivation : libère seulement les paniers non vendus")
    void liberer_paniersNonVendus() {
        service.libererProduits(offre(), 2);

        verify(stockClient).liberer(eq(10L), eq(6.0), anyString());
        verify(stockClient).liberer(eq(20L), eq(4.0), anyString());
    }
}
