package tn.esprit.zerorebut.reservations.exception;

import org.springframework.http.HttpStatus;

public class AccesException extends RuntimeException {

    private final HttpStatus statut;

    public AccesException(HttpStatus statut, String message) {
        super(message);
        this.statut = statut;
    }

    public HttpStatus getStatut() {
        return statut;
    }
}
