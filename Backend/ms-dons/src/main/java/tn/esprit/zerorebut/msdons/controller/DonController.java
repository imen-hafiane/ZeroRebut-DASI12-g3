package tn.esprit.zerorebut.msdons.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.zerorebut.msdons.dto.DonDTO;
import tn.esprit.zerorebut.msdons.entity.StatutDon;
import tn.esprit.zerorebut.msdons.entity.TypeDon;
import tn.esprit.zerorebut.msdons.service.DonService;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/dons")
public class DonController {

    @Autowired
    private DonService donService;

    @GetMapping
    public ResponseEntity<List<DonDTO>> getAllDons() {
        List<DonDTO> dons = donService.getAllDons();
        return ResponseEntity.ok(dons);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonDTO> getDonById(@PathVariable Long id) {
        DonDTO don = donService.getDonById(id);
        return ResponseEntity.ok(don);
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<DonDTO>> getDonsByStatut(@PathVariable StatutDon statut) {
        List<DonDTO> dons = donService.getDonsByStatut(statut);
        return ResponseEntity.ok(dons);
    }

    @GetMapping("/type/{typeDon}")
    public ResponseEntity<List<DonDTO>> getDonsByType(@PathVariable TypeDon typeDon) {
        List<DonDTO> dons = donService.getDonsByType(typeDon);
        return ResponseEntity.ok(dons);
    }

    @GetMapping("/donateur/{donateurId}")
    public ResponseEntity<List<DonDTO>> getDonsByDonateur(@PathVariable String donateurId) {
        List<DonDTO> dons = donService.getDonsByDonateur(donateurId);
        return ResponseEntity.ok(dons);
    }

    @GetMapping("/beneficiaire/{beneficiaireId}")
    public ResponseEntity<List<DonDTO>> getDonsByBeneficiaire(@PathVariable String beneficiaireId) {
        List<DonDTO> dons = donService.getDonsByReservePar(beneficiaireId);
        return ResponseEntity.ok(dons);
    }

    @PostMapping
    public ResponseEntity<DonDTO> createDon(
            @Valid @RequestBody DonDTO donDTO,
            @RequestHeader(value = "X-User-Id", required = false) String utilisateurId,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        // Un commerçant crée toujours le don à son nom
        if (utilisateurId != null && !roles.contains("ROLE_ADMIN")) {
            donDTO.setDonateurId(utilisateurId);
        }
        DonDTO createdDon = donService.createDon(donDTO);
        return new ResponseEntity<>(createdDon, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DonDTO> updateDon(
            @PathVariable Long id,
            @Valid @RequestBody DonDTO donDTO,
            @RequestHeader(value = "X-User-Id", required = false) String utilisateurId,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        verifierDonateur(id, utilisateurId, roles);
        DonDTO updatedDon = donService.updateDon(id, donDTO);
        return ResponseEntity.ok(updatedDon);
    }

    @PutMapping("/{id}/reserver")
    public ResponseEntity<DonDTO> reserverDon(
            @PathVariable Long id,
            @RequestBody Map<String, Object> reservationData,
            @RequestHeader(value = "X-User-Id", required = false) String utilisateurId,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!estAssociation(roles)) {
            verifierDonateur(id, utilisateurId, roles);
        }
        // Une association réserve toujours pour elle-même
        String beneficiaireId = estAssociation(roles)
                ? utilisateurId
                : reservationData.get("beneficiaireId").toString();
        String beneficiaireNom = reservationData.get("beneficiaireNom").toString();
        DonDTO reservedDon = donService.reserverDon(id, beneficiaireId, beneficiaireNom);
        return ResponseEntity.ok(reservedDon);
    }

    @PutMapping("/{id}/annuler-reservation")
    public ResponseEntity<DonDTO> annulerReservation(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String utilisateurId,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        if (!estAssociation(roles)) {
            verifierDonateur(id, utilisateurId, roles);
        } else if (!Objects.equals(utilisateurId, donService.getDonById(id).getReserveParId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce don est réservé par un autre bénéficiaire");
        }
        DonDTO don = donService.annulerReservation(id);
        return ResponseEntity.ok(don);
    }

    /** Sans en-tête X-User-Id, l'appel ne vient pas de la gateway (appel interne ou test local). */
    private void verifierDonateur(Long id, String utilisateurId, String roles) {
        if (utilisateurId != null && !roles.contains("ROLE_ADMIN")
                && !utilisateurId.equals(donService.getDonById(id).getDonateurId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce don appartient à un autre commerçant");
        }
    }

    /** Rôles transmis par la gateway ; un commerçant ou un administrateur garde ses droits. */
    private boolean estAssociation(String roles) {
        return roles.contains("ROLE_ASSOCIATION")
                && !roles.contains("ROLE_ADMIN") && !roles.contains("ROLE_COMMERCANT");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteDon(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String utilisateurId,
            @RequestHeader(value = "X-User-Roles", defaultValue = "") String roles) {
        verifierDonateur(id, utilisateurId, roles);
        donService.deleteDon(id);
        return ResponseEntity.ok(Map.of("message", "Don supprimé avec succès"));
    }
}
