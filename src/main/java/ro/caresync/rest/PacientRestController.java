package ro.caresync.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ro.caresync.application.IAdministrareConturiWorkflowService;
import ro.caresync.application.IAutentificareService;
import ro.caresync.domain.Administrator;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Pacient;
import ro.caresync.dto.PacientDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.UtilizatorJpaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/pacienti")
public class PacientRestController {

    private final UtilizatorJpaRepository utilizatorRepository;

    private final IAdministrareConturiWorkflowService
            administrareConturiService;

    private final IAutentificareService autentificareService;

    @Autowired
    public PacientRestController(
            UtilizatorJpaRepository utilizatorRepository,
            IAdministrareConturiWorkflowService administrareConturiService,
            IAutentificareService autentificareService
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.administrareConturiService = administrareConturiService;
        this.autentificareService = autentificareService;
    }

    // Listarea tuturor pacientilor
    @GetMapping
    public List<PacientDTO> totiPacientii(
            @RequestHeader("X-Auth-Token") String token
    ) {
        verificaAdministrator(token);

        return utilizatorRepository.findAll()
                .stream()
                .filter(Pacient.class::isInstance)
                .map(Pacient.class::cast)
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unui pacient dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<PacientDTO> cautaPacient(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        return utilizatorRepository.findById(id)
                .filter(Pacient.class::isInstance)
                .map(Pacient.class::cast)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Crearea unui cont de pacient
    @PostMapping
    public ResponseEntity<PacientDTO> creeazaPacient(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody CerereCrearePacient cerere
    ) {
        Pacient pacient = administrareConturiService.creeazaPacient(
                token,
                cerere.nume(),
                cerere.prenume(),
                new AdresaEmail(cerere.email()),
                cerere.parola(),
                cerere.telefon()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(pacient));
    }

    // Modificarea unui cont de pacient
    @PutMapping("/{id}")
    public ResponseEntity<PacientDTO> modificaPacient(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id,
            @Valid @RequestBody CerereModificarePacient cerere
    ) {
        Pacient pacient = administrareConturiService.modificaPacient(
                token,
                id,
                cerere.nume(),
                cerere.prenume(),
                new AdresaEmail(cerere.email()),
                cerere.telefon()
        );

        return ResponseEntity.ok(DTOMapper.toDTO(pacient));
    }

    // Dezactivarea unui cont de pacient
    @PatchMapping("/{id}/dezactivare")
    public ResponseEntity<Void> dezactiveazaPacient(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        if (utilizatorRepository.findById(id)
                .filter(Pacient.class::isInstance)
                .isEmpty()) {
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
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Operatia este permisa doar administratorilor."
            );
        }
    }

    // Date necesare pentru crearea unui pacient
    public record CerereCrearePacient(
            @NotBlank String nume,
            @NotBlank String prenume,
            @NotBlank @Email String email,
            @NotBlank String parola,
            @NotBlank String telefon
    ) {
    }

    // Date necesare pentru modificarea unui pacient
    public record CerereModificarePacient(
            @NotBlank String nume,
            @NotBlank String prenume,
            @NotBlank @Email String email,
            @NotBlank String telefon
    ) {
    }
}