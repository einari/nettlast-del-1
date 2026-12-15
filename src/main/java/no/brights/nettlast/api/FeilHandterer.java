package no.brights.nettlast.api;

import java.util.Comparator;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class FeilHandterer {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Valideringsfeil ugyldigInput(MethodArgumentNotValidException feil) {
        return feil.getBindingResult().getFieldErrors().stream()
                .min(Comparator.comparing(FieldError::getField))
                .map(f -> new Valideringsfeil(f.getField(), f.getDefaultMessage()))
                .orElse(new Valideringsfeil("", "ugyldig input"));
    }
}
