package tn.esprit.zerorebut.collecte.exception;

import tn.esprit.zerorebut.collecte.web.CollecteController;

import java.util.Map;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice(assignableTypes = CollecteController.class)
public class ConflitHandler {
    @ExceptionHandler({DataIntegrityViolationException.class, ConcurrencyFailureException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String,String> conflit() { return Map.of("message", "Conflit de mise à jour. Relancer la requête."); }
}
