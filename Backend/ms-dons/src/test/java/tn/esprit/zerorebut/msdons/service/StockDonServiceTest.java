package tn.esprit.zerorebut.msdons.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.zerorebut.msdons.client.StockClient;
import tn.esprit.zerorebut.msdons.entity.Don;
import tn.esprit.zerorebut.msdons.entity.StatutDon;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class StockDonServiceTest {

    @Mock StockClient stockClient;
    @InjectMocks StockDonService service;

    Don don;

    @BeforeEach
    void preparer() {
        don = new Don();
        don.setId(3L);
        don.setTitre("Pain");
        don.setQuantite(10);
        don.setIdArticleStock(42L);
    }

    @Test
    void creationRetireLaQuantiteDuStock() {
        service.ajuster(don, 0, service.quantiteRetenue(don));
        verify(stockClient).reserverPourDon(eq(42L), argThat(r -> r.quantite() == 10.0));
    }

    @Test
    void annulationRendLaQuantite() {
        don.setStatut(StatutDon.ANNULE);
        service.ajuster(don, 10, service.quantiteRetenue(don));
        verify(stockClient).liberer(eq(42L), eq(10.0), any());
    }

    @Test
    void donSansArticleNAppellePasLesStocks() {
        don.setIdArticleStock(null);
        assertThat(service.quantiteRetenue(don)).isZero();
        service.ajuster(don, 0, 0);
        verifyNoInteractions(stockClient);
    }
}
