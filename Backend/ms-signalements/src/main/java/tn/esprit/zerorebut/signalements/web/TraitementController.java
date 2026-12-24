package tn.esprit.zerorebut.signalements.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.zerorebut.signalements.dto.ActionRequest;
import tn.esprit.zerorebut.signalements.dto.ActionResponse;
import tn.esprit.zerorebut.signalements.service.ActionService;

@Tag(name = "Traitements")
@RestController
@RequestMapping("/api/traitements")
@RequiredArgsConstructor
public class TraitementController {

    private final ActionService service;

    @Operation(summary = "Demander une action corrective (ADMIN)",
            description = "Une demande enregistrée renvoie 201. Le statut indique EXECUTEE ou ECHOUEE.")
    @PostMapping("/{id}/actions")
    @ResponseStatus(HttpStatus.CREATED)
    public ActionResponse demander(@PathVariable @Positive Long id, @Valid @RequestBody ActionRequest request) {
        return service.demander(id, request);
    }
}
