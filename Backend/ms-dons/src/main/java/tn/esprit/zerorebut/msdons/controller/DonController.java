package tn.esprit.zerorebut.msdons.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.zerorebut.msdons.dto.DonDTO;
import tn.esprit.zerorebut.msdons.entity.StatutDon;
import tn.esprit.zerorebut.msdons.entity.TypeDon;
import tn.esprit.zerorebut.msdons.service.DonService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dons")
@CrossOrigin(origins = "*")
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
    public ResponseEntity<List<DonDTO>> getDonsByDonateur(@PathVariable Long donateurId) {
        List<DonDTO> dons = donService.getDonsByDonateur(donateurId);
        return ResponseEntity.ok(dons);
    }

    @GetMapping("/beneficiaire/{beneficiaireId}")
    public ResponseEntity<List<DonDTO>> getDonsByBeneficiaire(@PathVariable Long beneficiaireId) {
        List<DonDTO> dons = donService.getDonsByReservePar(beneficiaireId);
        return ResponseEntity.ok(dons);
    }

    @PostMapping
    public ResponseEntity<DonDTO> createDon(@Valid @RequestBody DonDTO donDTO) {
        DonDTO createdDon = donService.createDon(donDTO);
        return new ResponseEntity<>(createdDon, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DonDTO> updateDon(@PathVariable Long id, @Valid @RequestBody DonDTO donDTO) {
        DonDTO updatedDon = donService.updateDon(id, donDTO);
        return ResponseEntity.ok(updatedDon);
    }

    @PutMapping("/{id}/reserver")
    public ResponseEntity<DonDTO> reserverDon(
            @PathVariable Long id,
            @RequestBody Map<String, Object> reservationData) {
        Long beneficiaireId = Long.valueOf(reservationData.get("beneficiaireId").toString());
        String beneficiaireNom = reservationData.get("beneficiaireNom").toString();
        DonDTO reservedDon = donService.reserverDon(id, beneficiaireId, beneficiaireNom);
        return ResponseEntity.ok(reservedDon);
    }

    @PutMapping("/{id}/annuler-reservation")
    public ResponseEntity<DonDTO> annulerReservation(@PathVariable Long id) {
        DonDTO don = donService.annulerReservation(id);
        return ResponseEntity.ok(don);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteDon(@PathVariable Long id) {
        donService.deleteDon(id);
        return ResponseEntity.ok(Map.of("message", "Don supprimé avec succès"));
    }
}
