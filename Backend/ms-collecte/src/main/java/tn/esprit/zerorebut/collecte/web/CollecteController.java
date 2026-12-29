package tn.esprit.zerorebut.collecte.web;

import tn.esprit.zerorebut.collecte.domain.CreneauCollecte;
import tn.esprit.zerorebut.collecte.dto.Contrats;
import tn.esprit.zerorebut.collecte.service.CollecteService;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import jakarta.validation.Valid;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CollecteController {
    private final CollecteService service;
    CollecteController(CollecteService service) { this.service = service; }

    @PostMapping("/creneaux")
    @ResponseStatus(HttpStatus.CREATED)
    CreneauCollecte ouvrir(@Valid @RequestBody Contrats.Creneau c,
            @RequestHeader(value = Acces.UTILISATEUR, required = false) String utilisateur) {
        return service.ouvrir(c, utilisateur);
    }

    @GetMapping("/creneaux")
    List<CreneauCollecte> creneaux(@RequestParam(required = false) String commercant) {
        return service.creneauxOuverts(commercant);
    }

    @GetMapping("/collectes")
    List<Contrats.Vue> lister(@RequestHeader(value = Acces.UTILISATEUR, required = false) String utilisateur,
            @RequestHeader(value = Acces.ROLES, defaultValue = "") String roles) {
        return service.lister(Acces.estAdmin(roles) ? null : Acces.exiger(utilisateur));
    }

    @PostMapping("/collectes")
    @ResponseStatus(HttpStatus.CREATED)
    Contrats.Vue planifier(@Valid @RequestBody Contrats.Planification p,
            @RequestHeader(value = Acces.UTILISATEUR, required = false) String utilisateur,
            @RequestHeader(value = Acces.ROLES, defaultValue = "") String roles) {
        Acces.verifier(utilisateur, roles, p.idBeneficiaire(), p.idCommercant());
        return service.planifier(p);
    }

    @GetMapping("/collectes/{id}")
    Contrats.Vue consulter(@PathVariable Long id,
            @RequestHeader(value = Acces.UTILISATEUR, required = false) String utilisateur,
            @RequestHeader(value = Acces.ROLES, defaultValue = "") String roles) {
        Contrats.Vue vue = service.consulter(id);
        Acces.verifier(utilisateur, roles, vue.idBeneficiaire(), vue.idCommercant());
        return vue;
    }

    @GetMapping(value="/collectes/{id}/qrcode", produces=MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Map<String,String>> jeton(@PathVariable Long id,
            @RequestHeader(value = Acces.UTILISATEUR, required = false) String utilisateur,
            @RequestHeader(value = Acces.ROLES, defaultValue = "") String roles) {
        Acces.verifier(utilisateur, roles, service.consulter(id).idBeneficiaire());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("token", service.code(id)));
    }

    @GetMapping(value="/collectes/{id}/qrcode", produces=MediaType.IMAGE_PNG_VALUE)
    ResponseEntity<byte[]> image(@PathVariable Long id,
            @RequestHeader(value = Acces.UTILISATEUR, required = false) String utilisateur,
            @RequestHeader(value = Acces.ROLES, defaultValue = "") String roles) throws Exception {
        Acces.verifier(utilisateur, roles, service.consulter(id).idBeneficiaire());
        var matrice = new QRCodeWriter().encode(service.code(id), BarcodeFormat.QR_CODE, 280, 280);
        var sortie = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrice, "PNG", sortie);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.IMAGE_PNG).body(sortie.toByteArray());
    }

    @PostMapping("/collectes/{id}/confirmation")
    Contrats.Vue confirmer(@PathVariable Long id, @Valid @RequestBody Contrats.Scan scan,
            @RequestHeader(value = Acces.UTILISATEUR, required = false) String utilisateur,
            @RequestHeader(value = Acces.ROLES, defaultValue = "") String roles) {
        Acces.verifier(utilisateur, roles, service.consulter(id).idCommercant());
        return service.confirmer(id, scan);
    }

    @PostMapping("/collectes/{id}/annulation")
    Contrats.Vue annuler(@PathVariable Long id,
            @RequestHeader(value = Acces.UTILISATEUR, required = false) String utilisateur,
            @RequestHeader(value = Acces.ROLES, defaultValue = "") String roles) {
        Contrats.Vue vue = service.consulter(id);
        Acces.verifier(utilisateur, roles, vue.idBeneficiaire(), vue.idCommercant());
        return service.annuler(id);
    }
}
