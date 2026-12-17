package app.common;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Formate les erreurs HTTP de manière homogène pour les clients REST. */
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException ex) {
        var p=ProblemDetail.forStatus(HttpStatus.BAD_REQUEST); p.setTitle("Validation invalide");
        p.setDetail(ex.getBindingResult().getFieldErrors().stream().map(e->e.getField()+": "+e.getDefaultMessage()).reduce((a,b)->a+"; "+b).orElse("Requête invalide")); return p;
    }
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail badRequest(IllegalArgumentException ex) { var p=ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);p.setTitle("Requête invalide");p.setDetail(ex.getMessage());return p; }
    @ExceptionHandler(EntityNotFoundException.class)
    ProblemDetail notFound(EntityNotFoundException ex) { var p=ProblemDetail.forStatus(HttpStatus.NOT_FOUND);p.setTitle("Ressource introuvable");p.setDetail(ex.getMessage());return p; }
}
