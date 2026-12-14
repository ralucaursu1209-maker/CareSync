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
import ro.caresync.domain.Medic;
import ro.caresync.dto.MedicDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.UtilizatorJpaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/medici")
public class MedicRestController {

    private final UtilizatorJpaRepository utilizatorRepository;

    private final IAdministrareConturiWorkflowService
            administrareConturiService;

    private final IAutentificareService autentificareService;

    @Autowired
    public MedicRestController(
            UtilizatorJpaRepository utilizatorRepository,
            IAdministrareConturiWorkflowService administrareConturiService,
            IAutentificareService autentificareService
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.administrareConturiService = administrareConturiService;
        this.autentificareService = autentificareService;
    }

    // Listarea tuturor medicilor
    @GetMapping
    public List<MedicDTO> totiMedicii(
            @RequestHeader("X-Auth-Token") String token
    ) {
        verificaAdministrator(token);

        return utilizatorRepository.findAll()
                .stream()
                .filter(Medic.class::isInstance)
                .map(Medic.class::cast)
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unui medic dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<MedicDTO> cautaMedic(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        return utilizatorRepository.findById(id)
                .filter(Medic.class::isInstance)
                .map(Medic.class::cast)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Crearea unui cont de medic
    @PostMapping
    public ResponseEntity<MedicDTO> creeazaMedic(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody CerereCreareMedic cerere
    ) {
        Medic medic = administrareConturiService.creeazaMedic(
                token,
                cerere.nume(),
                cerere.prenume(),
                new AdresaEmail(cerere.email()),
                cerere.parola(),
                cerere.specializare()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(medic));
    }

    // Modificarea unui cont de medic
    @PutMapping("/{id}")
    public ResponseEntity<MedicDTO> modificaMedic(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id,
            @Valid @RequestBody CerereModificareMedic cerere
    ) {
        Medic medic = administrareConturiService.modificaMedic(
                token,
                id,
                cerere.nume(),
                cerere.prenume(),
                new AdresaEmail(cerere.email()),
                cerere.specializare()
        );

        return ResponseEntity.ok(DTOMapper.toDTO(medic));
    }

    // Dezactivarea unui cont de medic
    @PatchMapping("/{id}/dezactivare")
    public ResponseEntity<Void> dezactiveazaMedic(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        if (utilizatorRepository.findById(id)
                .filter(Medic.class::isInstance)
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

    // Date necesare pentru crearea unui medic
    public record CerereCreareMedic(
            @NotBlank String nume,
            @NotBlank String prenume,
            @NotBlank @Email String email,
            @NotBlank String parola,
            @NotBlank String specializare
    ) {
    }

    // Date necesare pentru modificarea unui medic
    public record CerereModificareMedic(
            @NotBlank String nume,
            @NotBlank String prenume,
            @NotBlank @Email String email,
            @NotBlank String specializare
    ) {
    }
}