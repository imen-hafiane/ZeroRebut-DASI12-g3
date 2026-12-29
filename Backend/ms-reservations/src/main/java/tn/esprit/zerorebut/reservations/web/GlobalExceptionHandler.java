package tn.esprit.zerorebut.reservations.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.esprit.zerorebut.reservations.exception.AccesException;
import tn.esprit.zerorebut.reservations.exception.RessourceIntrouvableException;
import tn.esprit.zerorebut.reservations.exception.ServiceIndisponibleException;

import java.util.Map;

/** Traduit les exceptions en réponses {"message": "..."}. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<Map<String, String>> requeteInvalide(RuntimeException e) {
        return reponse(HttpStatus.BAD_REQUEST, e);
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, String>> introuvable(RessourceIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler(ServiceIndisponibleException.class)
    public ResponseEntity<Map<String, String>> indisponible(ServiceIndisponibleException e) {
        return reponse(HttpStatus.SERVICE_UNAVAILABLE, e);
    }

    @ExceptionHandler(AccesException.class)
    public ResponseEntity<Map<String, String>> accesRefuse(AccesException e) {
        return reponse(e.getStatut(), e);
    }

    private ResponseEntity<Map<String, String>> reponse(HttpStatus statut, RuntimeException e) {
        return ResponseEntity.status(statut).body(Map.of("message", String.valueOf(e.getMessage())));
    }
}
