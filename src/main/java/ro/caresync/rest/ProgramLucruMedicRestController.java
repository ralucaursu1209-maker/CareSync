package ro.caresync.rest;

import jakarta.validation.Valid;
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
import ro.caresync.domain.ProgramLucruMedic;
import ro.caresync.dto.ProgramLucruMedicDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.ProgramLucruMedicJpaRepository;
import ro.caresync.persistence.UtilizatorJpaRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/programe-lucru")
public class ProgramLucruMedicRestController {

    private final ProgramLucruMedicJpaRepository programRepository;

    private final UtilizatorJpaRepository utilizatorRepository;

    private final IAdministrareClinicaWorkflowService
            administrareClinicaService;

    private final IAutentificareService autentificareService;

    @Autowired
    public ProgramLucruMedicRestController(
            ProgramLucruMedicJpaRepository programRepository,
            UtilizatorJpaRepository utilizatorRepository,
            IAdministrareClinicaWorkflowService administrareClinicaService,
            IAutentificareService autentificareService
    ) {
        this.programRepository = programRepository;
        this.utilizatorRepository = utilizatorRepository;
        this.administrareClinicaService = administrareClinicaService;
        this.autentificareService = autentificareService;
    }

    // Listarea tuturor programelor de lucru
    @GetMapping
    public List<ProgramLucruMedicDTO> toateProgramele(
            @RequestHeader("X-Auth-Token") String token
    ) {
        verificaAdministrator(token);

        return programRepository.findAll()
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unui program de lucru dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<ProgramLucruMedicDTO> cautaProgram(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        verificaAdministrator(token);

        return programRepository.findById(id)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Listarea programelor de lucru ale unui medic
    @GetMapping("/medic/{idMedic}")
    public List<ProgramLucruMedicDTO> programeMedic(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("idMedic") Long idMedic
    ) {
        verificaAdministrator(token);

        return programRepository.findByIdMedic(idMedic)
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Adaugarea unui program de lucru
    @PostMapping
    public ResponseEntity<ProgramLucruMedicDTO> adaugaProgramLucru(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody CerereCreareProgramLucru cerere
    ) {
        IntervalOrar interval = new IntervalOrar(
                cerere.inceput(),
                cerere.sfarsit()
        );

        ProgramLucruMedic program =
                administrareClinicaService.adaugaProgramLucru(
                        token,
                        cerere.idMedic(),
                        cerere.idCabinet(),
                        interval
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(program));
    }

    // Modificarea unui program de lucru
    @PutMapping("/{id}")
    public ResponseEntity<ProgramLucruMedicDTO> modificaProgramLucru(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id,
            @Valid @RequestBody CerereModificareProgramLucru cerere
    ) {
        IntervalOrar interval = new IntervalOrar(
                cerere.inceput(),
                cerere.sfarsit()
        );

        ProgramLucruMedic program =
                administrareClinicaService.modificaProgramLucru(
                        token,
                        id,
                        cerere.idCabinet(),
                        interval
                );

        return ResponseEntity.ok(DTOMapper.toDTO(program));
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

    // Date necesare pentru crearea unui program de lucru
    public record CerereCreareProgramLucru(
            @NotNull Long idMedic,
            @NotNull Long idCabinet,
            @NotNull LocalDateTime inceput,
            @NotNull LocalDateTime sfarsit
    ) {
    }

    // Date necesare pentru modificarea unui program de lucru
    public record CerereModificareProgramLucru(
            @NotNull Long idCabinet,
            @NotNull LocalDateTime inceput,
            @NotNull LocalDateTime sfarsit
    ) {
    }
}