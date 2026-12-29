package tn.esprit.zerorebut.offres.exception;

/** Levée quand un microservice distant (ex. MS1) ne répond pas. Traduite en HTTP 503. */
public class ServiceIndisponibleException extends RuntimeException {

    public ServiceIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
