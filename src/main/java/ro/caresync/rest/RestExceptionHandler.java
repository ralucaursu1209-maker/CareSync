package ro.caresync.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class RestExceptionHandler {

    // Tratarea argumentelor invalide
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<RaspunsEroare> trateazaArgumentInvalid(
            IllegalArgumentException exceptie
    ) {
        return construiesteRaspuns(
                HttpStatus.BAD_REQUEST,
                exceptie.getMessage()
        );
    }

    // Tratarea conflictelor cu regulile de business
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<RaspunsEroare> trateazaStareInvalida(
            IllegalStateException exceptie
    ) {
        if (exceptie.getCause() != null) {
            return construiesteRaspuns(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "A aparut o eroare interna."
            );
        }

        return construiesteRaspuns(
                HttpStatus.CONFLICT,
                exceptie.getMessage()
        );
    }

    // Tratarea erorilor de autentificare si autorizare
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<RaspunsEroare> trateazaEroareSecuritate(
            SecurityException exceptie
    ) {
        if ("Autentificare sau sesiune nevalidă."
                .equals(exceptie.getMessage())) {

            return construiesteRaspuns(
                    HttpStatus.UNAUTHORIZED,
                    "Autentificare sau sesiune nevalida."
            );
        }

        return construiesteRaspuns(
                HttpStatus.FORBIDDEN,
                "Acces nepermis."
        );
    }

    // Tratarea erorilor de validare a DTO-urilor
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RaspunsEroare> trateazaValidare(
            MethodArgumentNotValidException exceptie
    ) {
        String mesaj = exceptie.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(eroare ->
                        eroare.getField() + ": "
                                + eroare.getDefaultMessage())
                .distinct()
                .reduce((primul, urmatorul) ->
                        primul + "; " + urmatorul)
                .orElse("Datele transmise nu sunt valide.");

        return construiesteRaspuns(
                HttpStatus.BAD_REQUEST,
                mesaj
        );
    }

    // Tratarea cererilor fara header obligatoriu
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<RaspunsEroare> trateazaHeaderLipsa(
            MissingRequestHeaderException exceptie
    ) {
        if ("X-Auth-Token".equalsIgnoreCase(
                exceptie.getHeaderName())) {

            return construiesteRaspuns(
                    HttpStatus.UNAUTHORIZED,
                    "Tokenul de autentificare este obligatoriu."
            );
        }

        return construiesteRaspuns(
                HttpStatus.BAD_REQUEST,
                "Lipseste un header obligatoriu."
        );
    }

    // Tratarea obiectelor JSON invalide
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RaspunsEroare> trateazaJsonInvalid(
            HttpMessageNotReadableException exceptie
    ) {
        return construiesteRaspuns(
                HttpStatus.BAD_REQUEST,
                "Corpul cererii JSON este invalid."
        );
    }

    // Tratarea incalcarii constrangerilor bazei de date
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<RaspunsEroare> trateazaIntegritate(
            DataIntegrityViolationException exceptie
    ) {
        return construiesteRaspuns(
                HttpStatus.CONFLICT,
                "Operatia incalca o constrangere a bazei de date."
        );
    }

    // Construirea unui raspuns de eroare standardizat
    private ResponseEntity<RaspunsEroare> construiesteRaspuns(
            HttpStatus status,
            String mesaj
    ) {
        RaspunsEroare raspuns = new RaspunsEroare(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mesaj
        );

        return ResponseEntity
                .status(status)
                .body(raspuns);
    }

    // Structura raspunsului JSON de eroare
    public record RaspunsEroare(
            LocalDateTime timestamp,
            int status,
            String eroare,
            String mesaj
    ) {
    }
}