package ro.caresync.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ro.caresync.application.IConsultatieWorkflowService;
import ro.caresync.domain.Consultatie;
import ro.caresync.dto.ConsultatieDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.ConsultatieJpaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/consultatii")
public class ConsultatieRestController {

    private final ConsultatieJpaRepository consultatieRepository;

    private final IConsultatieWorkflowService consultatieWorkflowService;

    @Autowired
    public ConsultatieRestController(
            ConsultatieJpaRepository consultatieRepository,
            IConsultatieWorkflowService consultatieWorkflowService
    ) {
        this.consultatieRepository = consultatieRepository;
        this.consultatieWorkflowService = consultatieWorkflowService;
    }

    // Vizualizarea istoricului medical al unui pacient
    @GetMapping("/pacient/{idPacient}")
    public List<ConsultatieDTO> vizualizeazaIstoric(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("idPacient") Long idPacient
    ) {
        return consultatieWorkflowService
                .vizualizeazaIstoric(token, idPacient)
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unei consultatii din istoricul pacientului
    @GetMapping("/pacient/{idPacient}/{idConsultatie}")
    public ResponseEntity<ConsultatieDTO> cautaConsultatie(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("idPacient") Long idPacient,
            @PathVariable("idConsultatie") Long idConsultatie
    ) {
        boolean accesPermis = consultatieWorkflowService
                .vizualizeazaIstoric(token, idPacient)
                .stream()
                .anyMatch(consultatie ->
                        consultatie.getIdConsultatie()
                                .equals(idConsultatie));

        if (!accesPermis) {
            return ResponseEntity.notFound().build();
        }

        return consultatieRepository.findById(idConsultatie)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Inregistrarea unei consultatii
    @PostMapping
    public ResponseEntity<ConsultatieDTO> inregistreazaConsultatie(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody CerereInregistrareConsultatie cerere
    ) {
        Consultatie consultatie =
                consultatieWorkflowService.inregistreazaConsultatie(
                        token,
                        cerere.idProgramare(),
                        cerere.diagnostic(),
                        cerere.tratament()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(consultatie));
    }

    // Date necesare pentru inregistrarea unei consultatii
    public record CerereInregistrareConsultatie(
            @NotNull Long idProgramare,
            @NotBlank String diagnostic,
            @NotBlank String tratament
    ) {
    }
}