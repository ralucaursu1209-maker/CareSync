package ro.caresync.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ro.caresync.application.IProgramareWorkflowService;
import ro.caresync.domain.Programare;
import ro.caresync.dto.ProgramareDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.ProgramareJpaRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/programari")
public class ProgramareRestController {

    private final ProgramareJpaRepository programareRepository;

    private final IProgramareWorkflowService programareWorkflowService;

    @Autowired
    public ProgramareRestController(
            ProgramareJpaRepository programareRepository,
            IProgramareWorkflowService programareWorkflowService
    ) {
        this.programareRepository = programareRepository;
        this.programareWorkflowService = programareWorkflowService;
    }

    // Listarea programarilor accesibile utilizatorului
    @GetMapping
    public List<ProgramareDTO> toateProgramarile(
            @RequestHeader("X-Auth-Token") String token
    ) {
        return programareWorkflowService.vizualizeazaProgramari(token)
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unei programari dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<ProgramareDTO> cautaProgramare(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        boolean accesPermis = programareWorkflowService
                .vizualizeazaProgramari(token)
                .stream()
                .anyMatch(programare ->
                        programare.getIdProgramare().equals(id));

        if (!accesPermis) {
            return ResponseEntity.notFound().build();
        }

        return programareRepository.findById(id)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Crearea unei programari
    @PostMapping
    public ResponseEntity<ProgramareDTO> creeazaProgramare(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody CerereCreareProgramare cerere
    ) {
        Programare programare =
                programareWorkflowService.creeazaProgramare(
                        token,
                        cerere.idPacient(),
                        cerere.idMedic(),
                        cerere.idCabinet(),
                        cerere.idServiciuMedical(),
                        cerere.inceput()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(programare));
    }

    // Reprogramarea unei programari existente
    @PutMapping("/{id}")
    public ResponseEntity<ProgramareDTO> reprogrameazaProgramare(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id,
            @Valid @RequestBody CerereReprogramare cerere
    ) {
        Programare programare =
                programareWorkflowService.reprogrameazaProgramare(
                        token,
                        id,
                        cerere.idMedic(),
                        cerere.idCabinet(),
                        cerere.idServiciuMedical(),
                        cerere.inceput()
                );

        return ResponseEntity.ok(DTOMapper.toDTO(programare));
    }

    // Anularea unei programari
    @PatchMapping("/{id}/anulare")
    public ResponseEntity<ProgramareDTO> anuleazaProgramare(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        Programare programare =
                programareWorkflowService.anuleazaProgramare(
                        token,
                        id
                );

        return ResponseEntity.ok(DTOMapper.toDTO(programare));
    }

    // Date necesare pentru crearea unei programari
    public record CerereCreareProgramare(
            @NotNull Long idPacient,
            @NotNull Long idMedic,
            @NotNull Long idCabinet,
            @NotNull Long idServiciuMedical,
            @NotNull LocalDateTime inceput
    ) {
    }

    // Date necesare pentru reprogramare
    public record CerereReprogramare(
            @NotNull Long idMedic,
            @NotNull Long idCabinet,
            @NotNull Long idServiciuMedical,
            @NotNull LocalDateTime inceput
    ) {
    }
}
