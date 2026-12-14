package ro.caresync.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ro.caresync.application.IAdministrareClinicaWorkflowService;
import ro.caresync.domain.ServiciuMedical;
import ro.caresync.domain.SumaMonetara;
import ro.caresync.dto.ServiciuMedicalDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.ServiciuMedicalJpaRepository;

import java.util.Currency;
import java.util.List;

@RestController
@RequestMapping("/api/servicii-medicale")
public class ServiciuMedicalRestController {

    private final ServiciuMedicalJpaRepository serviciuRepository;

    private final IAdministrareClinicaWorkflowService
            administrareClinicaService;

    @Autowired
    public ServiciuMedicalRestController(
            ServiciuMedicalJpaRepository serviciuRepository,
            IAdministrareClinicaWorkflowService administrareClinicaService
    ) {
        this.serviciuRepository = serviciuRepository;
        this.administrareClinicaService = administrareClinicaService;
    }

    // Listarea tuturor serviciilor medicale
    @GetMapping
    public List<ServiciuMedicalDTO> toateServiciileMedicale() {
        return serviciuRepository.findAll()
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unui serviciu medical dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<ServiciuMedicalDTO> cautaServiciuMedical(
            @PathVariable("id") Long id
    ) {
        return serviciuRepository.findById(id)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Adaugarea unui serviciu medical
    @PostMapping
    public ResponseEntity<ServiciuMedicalDTO> adaugaServiciuMedical(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody ServiciuMedicalDTO dto
    ) {
        SumaMonetara tarif = new SumaMonetara(
                dto.tarif(),
                Currency.getInstance(dto.moneda())
        );

        ServiciuMedical serviciu =
                administrareClinicaService.adaugaServiciuMedical(
                        token,
                        dto.denumire(),
                        dto.durataMinute(),
                        tarif
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(serviciu));
    }

    // Modificarea unui serviciu medical
    @PutMapping("/{id}")
    public ResponseEntity<ServiciuMedicalDTO> modificaServiciuMedical(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id,
            @Valid @RequestBody ServiciuMedicalDTO dto
    ) {
        SumaMonetara tarif = new SumaMonetara(
                dto.tarif(),
                Currency.getInstance(dto.moneda())
        );

        ServiciuMedical serviciu =
                administrareClinicaService.modificaServiciuMedical(
                        token,
                        id,
                        dto.denumire(),
                        dto.durataMinute(),
                        tarif
                );

        return ResponseEntity.ok(DTOMapper.toDTO(serviciu));
    }

    // Dezactivarea unui serviciu medical
    @PatchMapping("/{id}/dezactivare")
    public ResponseEntity<Void> dezactiveazaServiciuMedical(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        administrareClinicaService.dezactiveazaServiciuMedical(
                token,
                id
        );

        return ResponseEntity.noContent().build();
    }

    // Activarea unui serviciu medical
    @PatchMapping("/{id}/activare")
    public ResponseEntity<Void> activeazaServiciuMedical(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id
    ) {
        administrareClinicaService.activeazaServiciuMedical(
                token,
                id
        );

        return ResponseEntity.noContent().build();
    }
}