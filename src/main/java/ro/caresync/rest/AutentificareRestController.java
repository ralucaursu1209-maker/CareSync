package ro.caresync.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ro.caresync.application.IAutentificareService;
import ro.caresync.domain.AdresaEmail;

@RestController
@RequestMapping("/api/autentificare")
public class AutentificareRestController {

    private final IAutentificareService autentificareService;

    @Autowired
    public AutentificareRestController(
            IAutentificareService autentificareService
    ) {
        this.autentificareService = autentificareService;
    }

    // Autentificarea unui utilizator
    @PostMapping("/login")
    public ResponseEntity<RaspunsAutentificare> autentifica(
            @Valid @RequestBody CerereAutentificare cerere
    ) {
        String token = autentificareService.autentifica(
                new AdresaEmail(cerere.email()),
                cerere.parola()
        );

        return ResponseEntity.ok(
                new RaspunsAutentificare(token)
        );
    }

    // Identificarea utilizatorului autentificat
    @GetMapping("/sesiune")
    public ResponseEntity<RaspunsSesiune> utilizatorAutentificat(
            @RequestHeader("X-Auth-Token") String token
    ) {
        Long idUtilizator =
                autentificareService.utilizatorAutentificat(token);

        return ResponseEntity.ok(
                new RaspunsSesiune(idUtilizator)
        );
    }

    // Deconectarea utilizatorului
    @PostMapping("/logout")
    public ResponseEntity<Void> deconecteaza(
            @RequestHeader("X-Auth-Token") String token
    ) {
        autentificareService.deconecteaza(token);

        return ResponseEntity.noContent().build();
    }

    // Date necesare pentru autentificare
    public record CerereAutentificare(
            @NotBlank @Email String email,
            @NotBlank String parola
    ) {
    }

    // Raspunsul primit dupa autentificare
    public record RaspunsAutentificare(
            String token
    ) {
    }

    // Datele sesiunii curente
    public record RaspunsSesiune(
            Long idUtilizator
    ) {
    }
}