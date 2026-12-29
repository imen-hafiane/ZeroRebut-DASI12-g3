package tn.esprit.zerorebut.signalements.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.esprit.zerorebut.signalements.domain.Priorite;
import tn.esprit.zerorebut.signalements.domain.StatutSignalement;
import tn.esprit.zerorebut.signalements.domain.TypeSignalement;
import tn.esprit.zerorebut.signalements.dto.*;
import tn.esprit.zerorebut.signalements.service.SignalementService;
import tn.esprit.zerorebut.signalements.service.Utilisateur;

import java.net.URI;

@Tag(name = "Signalements")
@RestController
@RequestMapping("/api/signalements")
@RequiredArgsConstructor
public class SignalementController {

    private final SignalementService service;

    @Operation(summary = "Soumettre un signalement")
    @PostMapping
    public ResponseEntity<SignalementResponse> creer(Authentication auth,
                                                      @Valid @RequestBody SignalementRequest request) {
        SignalementResponse s = service.creer(auth.getName(), request);
        return ResponseEntity.created(URI.create("/api/signalements/" + s.idSignalement())).body(s);
    }

    @Operation(summary = "Lister ses signalements ou tous les dossiers pour un administrateur")
    @GetMapping
    public PageResponse<SignalementResume> rechercher(Authentication auth,
            @RequestParam(required = false) StatutSignalement statut,
            @RequestParam(required = false) TypeSignalement type,
            @RequestParam(required = false) Priorite priorite,
            @RequestParam(required = false) @Positive Long idOffre,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.of(service.rechercher(Utilisateur.depuis(auth), statut, type, priorite,
                idOffre, PageRequest.of(page, size)));
    }

    @Operation(summary = "Consulter le dossier, ses preuves et son historique")
    @GetMapping("/{id}")
    public SignalementResponse obtenir(Authentication auth, @PathVariable @Positive Long id) {
        return service.obtenir(id, Utilisateur.depuis(auth));
    }

    @Operation(summary = "Modifier la description et la priorité avant examen")
    @PutMapping("/{id}")
    public SignalementResponse modifier(Authentication auth, @PathVariable @Positive Long id,
                                        @Valid @RequestBody SignalementUpdateRequest request) {
        return service.modifier(id, Utilisateur.depuis(auth), request);
    }

    @Operation(summary = "Joindre une photo déjà hébergée")
    @PostMapping("/{id}/preuves")
    @ResponseStatus(HttpStatus.CREATED)
    public PreuveResponse ajouterPreuve(Authentication auth, @PathVariable @Positive Long id,
                                       @Valid @RequestBody PreuveRequest request) {
        return service.ajouterPreuve(id, Utilisateur.depuis(auth), request);
    }

    @Operation(summary = "Retirer une preuve avant examen")
    @DeleteMapping("/{id}/preuves/{idPreuve}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerPreuve(Authentication auth, @PathVariable @Positive Long id,
                                @PathVariable @Positive Long idPreuve) {
        service.supprimerPreuve(id, Utilisateur.depuis(auth), idPreuve);
    }

    @Operation(summary = "Commencer l'examen du dossier (ADMIN)")
    @PutMapping("/{id}/examiner")
    public SignalementResponse examiner(@PathVariable @Positive Long id) {
        return service.examiner(id);
    }

    @Operation(summary = "Accepter ou rejeter le signalement (ADMIN)")
    @PutMapping("/{id}/traiter")
    public TraitementResponse traiter(Authentication auth, @PathVariable @Positive Long id,
                                       @Valid @RequestBody TraitementRequest request) {
        return service.traiter(id, auth.getName(), request);
    }
}
