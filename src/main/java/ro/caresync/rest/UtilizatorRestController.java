package ro.caresync.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import ro.caresync.application.IAdministrareConturiWorkflowService;
import ro.caresync.application.IAutentificareService;
import ro.caresync.domain.Administrator;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.dto.UtilizatorDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.UtilizatorJpaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/utilizatori")
public class UtilizatorRestController {

    private final UtilizatorJpaRepository utilizatorRepository;

    private final IAdministrareConturiWorkflowService
            administrareConturiService;

    private final IAutentificareService autentificareService;

    @Autowired
    public UtilizatorRestController(
            UtilizatorJpaRepository utilizatorRepository,
            IAdministrareConturiWorkflowService administrareConturiService,
            IAutentificareService autentificareService
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.administrareConturiService = administrareConturiService;
        this.autentificareService = autentificareService;
    }

    // Listarea tuturor utilizatorilor
    @GetMapping
    public List<UtilizatorDTO> totiUtilizatorii(
            @RequestHeader("X-Auth-Token") String token
    ) {
        verificaAdministrator(token);

        return utilizatorRepository.findAll()
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unui utilizator dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<UtilizatorDTO> cautaUtilizator(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        return utilizatorRepository.findById(id)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Crearea unui cont de administrator
    @PostMapping("/administratori")
    public ResponseEntity<UtilizatorDTO> creeazaAdministrator(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody CerereCreareAdministrator cerere
    ) {
        Administrator administrator =
                administrareConturiService.creeazaAdministrator(
                        token,
                        cerere.nume(),
                        cerere.prenume(),
                        new AdresaEmail(cerere.email()),
                        cerere.parola()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(administrator));
    }

    // Modificarea unui cont de administrator
    @PutMapping("/administratori/{id}")
    public ResponseEntity<UtilizatorDTO> modificaAdministrator(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id,
            @Valid @RequestBody CerereModificareAdministrator cerere
    ) {
        Administrator administrator =
                administrareConturiService.modificaAdministrator(
                        token,
                        id,
                        cerere.nume(),
                        cerere.prenume(),
                        new AdresaEmail(cerere.email())
                );

        return ResponseEntity.ok(DTOMapper.toDTO(administrator));
    }

    // Dezactivarea unui cont de utilizator
    @PatchMapping("/{id}/dezactivare")
    public ResponseEntity<Void> dezactiveazaUtilizator(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        if (!utilizatorRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        administrareConturiService.dezactiveazaCont(token, id);

        return ResponseEntity.noContent().build();
    }

    // Verificarea drepturilor administratorului
    private void verificaAdministrator(String token) {
        Long idUtilizator =
                autentificareService.utilizatorAutentificat(token);

        boolean administrator = utilizatorRepository
                .findById(idUtilizator)
                .filter(Administrator.class::isInstance)
                .filter(utilizator -> utilizator.isActiv())
                .isPresent();

        if (!administrator) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Operatia este permisa doar administratorilor."
            );
        }
    }

    // Date necesare pentru crearea unui administrator
    public record CerereCreareAdministrator(
            @NotBlank String nume,
            @NotBlank String prenume,
            @NotBlank @Email String email,
            @NotBlank String parola
    ) {
    }

    // Date necesare pentru modificarea unui administrator
    public record CerereModificareAdministrator(
            @NotBlank String nume,
            @NotBlank String prenume,
            @NotBlank @Email String email
    ) {
    }
}