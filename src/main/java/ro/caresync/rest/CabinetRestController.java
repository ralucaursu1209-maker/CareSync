package ro.caresync.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ro.caresync.application.IAdministrareClinicaWorkflowService;
import ro.caresync.domain.Cabinet;
import ro.caresync.dto.CabinetDTO;
import ro.caresync.dto.DTOMapper;
import ro.caresync.persistence.CabinetJpaRepository;

import java.util.List;

@RestController
@RequestMapping("/api/cabinete")
public class CabinetRestController {

    private final CabinetJpaRepository cabinetRepository;

    private final IAdministrareClinicaWorkflowService
            administrareClinicaService;

    @Autowired
    public CabinetRestController(
            CabinetJpaRepository cabinetRepository,
            IAdministrareClinicaWorkflowService administrareClinicaService
    ) {
        this.cabinetRepository = cabinetRepository;
        this.administrareClinicaService = administrareClinicaService;
    }

    // Listarea tuturor cabinetelor
    @GetMapping
    public List<CabinetDTO> toateCabinetele() {
        return cabinetRepository.findAll()
                .stream()
                .map(DTOMapper::toDTO)
                .toList();
    }

    // Cautarea unui cabinet dupa ID
    @GetMapping("/{id}")
    public ResponseEntity<CabinetDTO> cautaCabinet(
            @PathVariable("id") Long id
    ) {
        return cabinetRepository.findById(id)
                .map(DTOMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Adaugarea unui cabinet
    @PostMapping
    public ResponseEntity<CabinetDTO> adaugaCabinet(
            @RequestHeader("X-Auth-Token") String token,
            @Valid @RequestBody CabinetDTO dto
    ) {
        Cabinet cabinet = administrareClinicaService.adaugaCabinet(
                token,
                dto.denumire(),
                dto.locatie()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(DTOMapper.toDTO(cabinet));
    }

    // Modificarea unui cabinet
    @PutMapping("/{id}")
    public ResponseEntity<CabinetDTO> modificaCabinet(
            @RequestHeader("X-Auth-Token") String token,
            @PathVariable("id") Long id,
            @Valid @RequestBody CabinetDTO dto
    ) {
        Cabinet cabinet = administrareClinicaService.modificaCabinet(
                token,
                id,
                dto.denumire(),
                dto.locatie()
        );

        return ResponseEntity.ok(DTOMapper.toDTO(cabinet));
    }
}