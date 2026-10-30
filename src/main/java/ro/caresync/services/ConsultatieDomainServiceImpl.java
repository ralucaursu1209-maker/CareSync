package ro.caresync.services;

import org.springframework.stereotype.Service;
import ro.caresync.domain.Consultatie;
import ro.caresync.domain.Programare;
import ro.caresync.domain.StatusProgramare;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ConsultatieDomainServiceImpl
        implements IConsultatieDomainService {

    private final IConsultatieEntityRepository consultatieRepository;
    private final IProgramareEntityRepository programareRepository;
    private final IProgramareDomainService programareService;

    public ConsultatieDomainServiceImpl(
            IConsultatieEntityRepository consultatieRepository,
            IProgramareEntityRepository programareRepository,
            IProgramareDomainService programareService
    ) {
        this.consultatieRepository = consultatieRepository;
        this.programareRepository = programareRepository;
        this.programareService = programareService;
    }

    @Override
    public Consultatie inregistreazaConsultatie(
            UUID programareId,
            UUID medicId,
            LocalDateTime acum,
            String diagnostic,
            String tratament
    ) {
        Objects.requireNonNull(
                programareId, "Programarea este obligatorie."
        );
        Objects.requireNonNull(
                medicId, "Medicul este obligatoriu."
        );
        Objects.requireNonNull(
                acum, "Momentul curent este obligatoriu."
        );

        synchronized (programareService) {
            Programare programare = programareRepository
                    .cautaDupaId(programareId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Programarea nu există."
                    ));

            if (!medicId.equals(programare.getMedicId())) {
                throw new IllegalStateException(
                        "Medicul nu este atribuit acestei programări."
                );
            }

            if (programare.getStatus() != StatusProgramare.ACTIVA) {
                throw new IllegalStateException(
                        "Programarea trebuie să fie activă."
                );
            }

            if (acum.isBefore(programare.getInterval().inceput())) {
                throw new IllegalStateException(
                        "Consultația nu poate fi înregistrată înainte "
                                + "de începerea programării."
                );
            }

            if (consultatieRepository
                    .cautaDupaProgramare(programareId).isPresent()) {
                throw new IllegalStateException(
                        "Programarea are deja o consultație."
                );
            }

            Consultatie consultatie = new Consultatie(
                    UUID.randomUUID(),
                    programareId,
                    acum,
                    diagnostic,
                    tratament
            );

            consultatieRepository.salveaza(consultatie);
            programare.finalizeaza();
            programareRepository.salveaza(programare);

            return consultatie;
        }
    }

    @Override
    public List<Consultatie> istoricPacient(UUID pacientId) {
        Objects.requireNonNull(
                pacientId, "Pacientul este obligatoriu."
        );

        synchronized (programareService) {
            Set<UUID> programariPacient = programareRepository
                    .cautaDupaPacient(pacientId)
                    .stream()
                    .map(Programare::getId)
                    .collect(Collectors.toSet());

            return consultatieRepository.toate()
                    .stream()
                    .filter(c -> programariPacient.contains(
                            c.getProgramareId()
                    ))
                    .sorted(Comparator
                            .comparing(Consultatie::getDataConsultatiei)
                            .thenComparing(Consultatie::getId))
                    .toList();
        }
    }
}