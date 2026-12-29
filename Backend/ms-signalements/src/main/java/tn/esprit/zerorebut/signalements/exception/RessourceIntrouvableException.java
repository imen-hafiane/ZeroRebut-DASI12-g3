package tn.esprit.zerorebut.signalements.exception;

public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String ressource, Long id) {
        super(ressource + " introuvable (id " + id + ")");
    }
}
