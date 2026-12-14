package ro.caresync.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ro.caresync.domain.Consultatie;
import ro.caresync.domain.Programare;
import ro.caresync.domain.StatusProgramare;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ConsultatieDomainServiceImpl
        implements IConsultatieDomainService {

    private final IConsultatieEntityRepository consultatieRepository;
    private final IProgramareEntityRepository programareRepository;
    private final IProgramareDomainService programareService;
    private final GeneratorId generatorId;

    @Autowired
    public ConsultatieDomainServiceImpl(
            IConsultatieEntityRepository consultatieRepository,
            IProgramareEntityRepository programareRepository,
            IProgramareDomainService programareService,
            GeneratorId generatorId
    ) {
        this.consultatieRepository = consultatieRepository;
        this.programareRepository = programareRepository;
        this.programareService = programareService;
        this.generatorId = generatorId;
    }

    @Override
    public Consultatie inregistreazaConsultatie(
            Long idProgramare,
            Long idMedic,
            LocalDateTime acum,
            String diagnostic,
            String tratament
    ) {
        Objects.requireNonNull(
                idProgramare,
                "ID-ul programării este obligatoriu."
        );

        Objects.requireNonNull(
                idMedic,
                "ID-ul medicului este obligatoriu."
        );

        Objects.requireNonNull(
                acum,
                "Momentul curent este obligatoriu."
        );

        synchronized (programareService) {

            Programare programare = programareRepository
                    .cautaDupaId(idProgramare)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Programarea nu există."
                    ));

            if (!programare.getIdMedic().equals(idMedic)) {
                throw new IllegalStateException(
                        "Programarea nu aparține medicului."
                );
            }

            if (programare.getStatus() != StatusProgramare.ACTIVA) {
                throw new IllegalStateException(
                        "Programarea trebuie să fie activă."
                );
            }

            if (acum.isBefore(programare.getInterval().inceput())) {
                throw new IllegalStateException(
                        "Consultația nu poate fi înregistrată înainte de începerea programării."
                );
            }

            if (consultatieRepository
                    .cautaDupaProgramare(idProgramare)
                    .isPresent()) {

                throw new IllegalStateException(
                        "Există deja o consultație pentru această programare."
                );
            }

            Consultatie consultatie = new Consultatie(
                    generatorId.urmatorulId(),
                    idProgramare,
                    acum,
                    diagnostic,
                    tratament
            );

            Consultatie consultatieSalvata =
                    consultatieRepository.salveaza(consultatie);

            programare.finalizeaza();

            programareRepository.salveaza(programare);

            return consultatieSalvata;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Consultatie> istoricPacient(Long idPacient) {

        Objects.requireNonNull(
                idPacient,
                "ID-ul pacientului este obligatoriu."
        );

        synchronized (programareService) {

            Set<Long> idProgramari = programareRepository
                    .cautaDupaPacient(idPacient)
                    .stream()
                    .map(Programare::getIdProgramare)
                    .collect(Collectors.toSet());

            return consultatieRepository
                    .toate()
                    .stream()
                    .filter(c -> idProgramari.contains(
                            c.getIdProgramare()
                    ))
                    .sorted(
                            Comparator.comparing(
                                    Consultatie::getDataConsultatiei
                            ).thenComparing(
                                    Consultatie::getIdConsultatie
                            )
                    )
                    .toList();
        }
    }
}