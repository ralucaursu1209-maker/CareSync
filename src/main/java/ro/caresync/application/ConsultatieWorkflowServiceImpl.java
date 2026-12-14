package ro.caresync.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ro.caresync.domain.*;
import ro.caresync.services.IConsultatieDomainService;
import ro.caresync.services.IProgramareEntityRepository;
import ro.caresync.services.IUtilizatorEntityRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class ConsultatieWorkflowServiceImpl
        implements IConsultatieWorkflowService {

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final IProgramareEntityRepository programareRepository;
    private final IConsultatieDomainService consultatieService;
    private final IAutentificareService autentificareService;

    @Autowired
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
            Long idProgramare,
            String diagnostic,
            String tratament
    ) {
        Utilizator solicitant = solicitantAutentificat(token);

        if (!(solicitant instanceof Medic)) {
            throw new SecurityException(
                    "Numai medicul poate înregistra consultația."
            );
        }

        Programare programare = gasesteProgramare(idProgramare);

        if (!solicitant.getIdUtilizator()
                .equals(programare.getIdMedic())) {
            throw new SecurityException(
                    "Programarea nu este atribuită acestui medic."
            );
        }

        return consultatieService.inregistreazaConsultatie(
                idProgramare,
                solicitant.getIdUtilizator(),
                LocalDateTime.now(),
                diagnostic,
                tratament
        );
    }

    @Override
    public List<Consultatie> vizualizeazaIstoric(
            String token,
            Long idPacient
    ) {
        Utilizator solicitant = solicitantAutentificat(token);

        Objects.requireNonNull(
                idPacient,
                "ID-ul pacientului este obligatoriu."
        );

        if (solicitant instanceof Pacient) {
            if (!solicitant.getIdUtilizator().equals(idPacient)) {
                throw new SecurityException(
                        "Poți consulta numai istoricul propriu."
                );
            }

            return consultatieService.istoricPacient(idPacient);
        }

        if (solicitant instanceof Medic) {
            boolean areProgramareActiva = programareRepository
                    .cautaDupaMedic(solicitant.getIdUtilizator())
                    .stream()
                    .anyMatch(p ->
                            idPacient.equals(p.getIdPacient())
                                    && p.getStatus()
                                    == StatusProgramare.ACTIVA
                    );

            if (!areProgramareActiva) {
                throw new SecurityException(
                        "Nu ai o programare activă pentru acest pacient."
                );
            }

            return consultatieService.istoricPacient(idPacient);
        }

        throw new SecurityException(
                "Rolul nu permite accesul la istoricul medical."
        );
    }

    private Utilizator solicitantAutentificat(String token) {
        Long idUtilizator =
                autentificareService.utilizatorAutentificat(token);

        Utilizator utilizator = utilizatorRepository
                .cautaDupaId(idUtilizator)
                .orElseThrow(() -> new SecurityException(
                        "Utilizatorul nu există."
                ));

        if (!utilizator.isActiv()) {
            throw new SecurityException(
                    "Contul este dezactivat."
            );
        }

        return utilizator;
    }

    private Programare gasesteProgramare(Long idProgramare) {
        Objects.requireNonNull(
                idProgramare,
                "ID-ul programării este obligatoriu."
        );

        return programareRepository.cautaDupaId(idProgramare)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Programarea nu există."
                ));
    }
}