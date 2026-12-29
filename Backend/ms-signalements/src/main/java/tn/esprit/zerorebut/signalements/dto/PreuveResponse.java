package tn.esprit.zerorebut.signalements.dto;

import java.time.LocalDateTime;

public record PreuveResponse(Long idPreuve, String urlFichier, String typeFichier, LocalDateTime dateAjout) {}
