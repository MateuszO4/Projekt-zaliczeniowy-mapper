package pl.cougotuje.api;

import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ObslugaBledow {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Dto.Blad walidacja(MethodArgumentNotValidException e) {
        String komunikat = e.getBindingResult().getFieldErrors().stream()
                .map(blad -> blad.getField() + ": " + blad.getDefaultMessage())
                .sorted().distinct().collect(Collectors.joining(" "));
        return new Dto.Blad(komunikat);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Dto.Blad niepoprawneDane() {
        return new Dto.Blad("Podaj obiekt JSON z polami właściwego typu. ID musi być liczbą całkowitą.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Dto.Blad niepoprawneId() {
        return new Dto.Blad("ID przepisu musi być liczbą całkowitą.");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Dto.Blad> bladZadania(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new Dto.Blad(e.getReason()));
    }
}
