package tn.esprit.zerorebut.signalements.web;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.esprit.zerorebut.signalements.exception.RegleMetierException;
import tn.esprit.zerorebut.signalements.exception.RessourceIntrouvableException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    ProblemDetail introuvable(RessourceIntrouvableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    ProblemDetail conflit(RegleMetierException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    ProblemDetail concurrence() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Modification concurrente, veuillez réessayer");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException ex) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> erreurs.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return donneesInvalides(erreurs);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    ProblemDetail validationMethode(HandlerMethodValidationException ex) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        ex.getAllValidationResults().forEach(resultat -> resultat.getResolvableErrors().forEach(erreur -> {
            String champ = erreur instanceof FieldError field ? field.getField()
                    : resultat.getMethodParameter().getParameterName();
            erreurs.putIfAbsent(champ, erreur.getDefaultMessage());
        }));
        return donneesInvalides(erreurs);
    }

    private ProblemDetail donneesInvalides(Map<String, String> erreurs) {
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Données invalides");
        probleme.setProperty("erreurs", erreurs);
        return probleme;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail parametre() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Paramètre de requête invalide");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail corpsInvalide() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "JSON illisible ou valeur non reconnue");
    }
}
