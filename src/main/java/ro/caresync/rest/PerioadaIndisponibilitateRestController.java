package ro.caresync.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import ro.caresync.application.IAdministrareClinicaWorkflowService;
import ro.caresync.application.IAutentificareService;
import ro.caresync.domain.Administrator;
import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.PerioadaIndisponibilitate;
import ro.caresync.dto.PerioadaIndisponibilitateDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.PerioadaIndisponibilitateJpaRepository;
import ro.caresync.persistence.UtilizatorJpaRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/indisponibilitati")
public class PerioadaIndisponibilitateRestController {

    private final PerioadaIndisponibilitateJpaRepository
            indisponibilitateRepository;

    private final UtilizatorJpaRepository utilizatorRepository;

    private final IAdministrareClinicaWorkflowService
            administrareClinicaService;

    private final IAutentificareService autentificareService;

    @Autowired
    public PerioadaIndisponibilitateRestController(
            PerioadaIndisponibilitateJpaRepository indisponibilitateRepository,
            UtilizatorJpaRepository utilizatorRepository,
            IAdministrareClinicaWorkflowService administrareClinicaService,
            IAutentificareService autentificareService
    ) {
        this.indisponibilitateRepository = indisponibilitateRepository;
        this.utilizatorRepository = utilizatorRepository;
        this.administrareClinicaService = administrareClinicaService;
        this.autentificareService = autentificareService;
    }

    // Listarea tuturor perioadelor de indisponibilitate
    @GetMapping
    public List<PerioadaIndisponibilitateDTO> toateIndisponibilitatile(
            @RequestHeader("X-Auth-Token") String token
    ) {
        verificaAdministrator(token);

        return indisponibilitateRepository.findAll()
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unei perioade de indisponibilitate dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<PerioadaIndisponibilitateDTO> cautaIndisponibilitate(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        return indisponibilitateRepository.findById(id)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Listarea indisponibilitatilor unui medic
    @GetMapping("/medic/{idMedic}")
    public List<PerioadaIndisponibilitateDTO> indisponibilitatiMedic(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("idMedic") Long idMedic
    ) {
        verificaAdministrator(token);

        return indisponibilitateRepository.findByIdMedic(idMedic)
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Listarea indisponibilitatilor unui cabinet
    @GetMapping("/cabinet/{idCabinet}")
    public List<PerioadaIndisponibilitateDTO> indisponibilitatiCabinet(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("idCabinet") Long idCabinet
    ) {
        verificaAdministrator(token);

        return indisponibilitateRepository.findByIdCabinet(idCabinet)
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Adaugarea unei indisponibilitati pentru un medic
    @PostMapping("/medic/{idMedic}")
    public ResponseEntity<PerioadaIndisponibilitateDTO>
    adaugaIndisponibilitateMedic(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("idMedic") Long idMedic,
            @Valid @RequestBody CerereIndisponibilitate cerere
    ) {
        IntervalOrar interval = new IntervalOrar(
                cerere.inceput(),
                cerere.sfarsit()
        );

        PerioadaIndisponibilitate indisponibilitate =
                administrareClinicaService.adaugaIndisponibilitateMedic(
                        token,
                        idMedic,
                        interval,
                        cerere.motiv()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(indisponibilitate));
    }

    // Adaugarea unei indisponibilitati pentru un cabinet
    @PostMapping("/cabinet/{idCabinet}")
    public ResponseEntity<PerioadaIndisponibilitateDTO>
    adaugaIndisponibilitateCabinet(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("idCabinet") Long idCabinet,
            @Valid @RequestBody CerereIndisponibilitate cerere
    ) {
        IntervalOrar interval = new IntervalOrar(
                cerere.inceput(),
                cerere.sfarsit()
        );

        PerioadaIndisponibilitate indisponibilitate =
                administrareClinicaService.adaugaIndisponibilitateCabinet(
                        token,
                        idCabinet,
                        interval,
                        cerere.motiv()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(indisponibilitate));
    }

    // Modificarea unei perioade de indisponibilitate
    @PutMapping("/{id}")
    public ResponseEntity<PerioadaIndisponibilitateDTO>
    modificaIndisponibilitate(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id,
            @Valid @RequestBody CerereIndisponibilitate cerere
    ) {
        IntervalOrar interval = new IntervalOrar(
                cerere.inceput(),
                cerere.sfarsit()
        );

        PerioadaIndisponibilitate indisponibilitate =
                administrareClinicaService.modificaIndisponibilitate(
                        token,
                        id,
                        interval,
                        cerere.motiv()
                );

        return ResponseEntity.ok(
                DTOMapper.toDTO(indisponibilitate)
        );
    }

    // Eliminarea unei perioade de indisponibilitate
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminaIndisponibilitate(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        if (!indisponibilitateRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        administrareClinicaService.eliminaIndisponibilitate(
                token,
                id
        );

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

    // Date necesare pentru adaugarea sau modificarea indisponibilitatii
    public record CerereIndisponibilitate(
            @NotNull LocalDateTime inceput,
            @NotNull LocalDateTime sfarsit,
            @NotBlank String motiv
    ) {
    }
}