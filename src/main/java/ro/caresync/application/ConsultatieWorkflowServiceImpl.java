package ro.caresync.application;

import org.springframework.stereotype.Service;
import ro.caresync.domain.*;
import ro.caresync.services.IConsultatieDomainService;
import ro.caresync.services.IProgramareEntityRepository;
import ro.caresync.services.IUtilizatorEntityRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class ConsultatieWorkflowServiceImpl
        implements IConsultatieWorkflowService {

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final IProgramareEntityRepository programareRepository;
    private final IConsultatieDomainService consultatieService;
    private final IAutentificareService autentificareService;

    public ConsultatieWorkflowServiceImpl(
            IUtilizatorEntityRepository utilizatorRepository,
            IProgramareEntityRepository programareRepository,
            IConsultatieDomainService consultatieService,
            IAutentificareService autentificareService
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.programareRepository = programareRepository;
        this.consultatieService = consultatieService;
        this.autentificareService = autentificareService;
    }

    @Override
    public Consultatie inregistreazaConsultatie(
            String token,
            UUID programareId,
            String diagnostic,
            String tratament
    ) {
        Utilizator solicitant = solicitantAutentificat(token);

        if (!(solicitant instanceof Medic)) {
            throw new SecurityException(
                    "Numai medicul poate înregistra consultația."
            );
        }

        Programare programare = gasesteProgramare(programareId);

        if (!solicitant.getId().equals(programare.getMedicId())) {
            throw new SecurityException(
                    "Programarea nu este atribuită acestui medic."
            );
        }

        return consultatieService.inregistreazaConsultatie(
                programareId,
                solicitant.getId(),
                LocalDateTime.now(),
                diagnostic,
                tratament
        );
    }

    @Override
    public List<Consultatie> vizualizeazaIstoric(
            String token,
            UUID pacientId
    ) {
        Utilizator solicitant = solicitantAutentificat(token);

        Objects.requireNonNull(
                pacientId, "ID-ul pacientului este obligatoriu."
        );

        if (solicitant instanceof Pacient) {
            if (!solicitant.getId().equals(pacientId)) {
                throw new SecurityException(
                        "Poți consulta numai istoricul propriu."
                );
            }

            return consultatieService.istoricPacient(pacientId);
        }

        if (solicitant instanceof Medic) {
            boolean areProgramareActiva = programareRepository
                    .cautaDupaMedic(solicitant.getId())
                    .stream()
                    .anyMatch(p ->
                            pacientId.equals(p.getPacientId())
                                    && p.getStatus()
                                    == StatusProgramare.ACTIVA
                    );

            if (!areProgramareActiva) {
                throw new SecurityException(
                        "Nu ai o programare activă pentru acest pacient."
                );
            }

            return consultatieService.istoricPacient(pacientId);
        }

        throw new SecurityException(
                "Rolul nu permite accesul la istoricul medical."
        );
    }

    private Utilizator solicitantAutentificat(String token) {
        UUID utilizatorId =
                autentificareService.utilizatorAutentificat(token);

        Utilizator utilizator = utilizatorRepository
                .cautaDupaId(utilizatorId)
                .orElseThrow(() -> new SecurityException(
                        "Utilizatorul nu există."
                ));

        if (!utilizator.isActiv()) {
            throw new SecurityException("Contul este dezactivat.");
        }

        return utilizator;
    }

    private Programare gasesteProgramare(UUID id) {
        Objects.requireNonNull(
                id, "ID-ul programării este obligatoriu."
        );

        return programareRepository.cautaDupaId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Programarea nu există."
                ));
    }
}