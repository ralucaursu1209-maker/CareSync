package ro.caresync.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;
import ro.caresync.domain.StatusProgramare;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@Transactional
public class ProgramareDomainServiceImpl
        implements IProgramareDomainService {

    private final IProgramareEntityRepository programareRepository;
    private final IDisponibilitateRepository disponibilitateRepository;
    private final IProgramareEntityFactory programareFactory;

    public ProgramareDomainServiceImpl(
            IProgramareEntityRepository programareRepository,
            IDisponibilitateRepository disponibilitateRepository,
            IProgramareEntityFactory programareFactory
    ) {
        this.programareRepository = programareRepository;
        this.disponibilitateRepository = disponibilitateRepository;
        this.programareFactory = programareFactory;
    }

    @Override
    @Transactional(readOnly = true)
    public synchronized boolean esteDisponibil(
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            IntervalOrar interval
    ) {
        return verificaDisponibilitate(
                idPacient,
                idMedic,
                idCabinet,
                interval,
                null
        );
    }

    private boolean verificaDisponibilitate(
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            IntervalOrar interval,
            Long idProgramareExclusa
    ) {
        Objects.requireNonNull(
                idPacient, "Pacientul este obligatoriu."
        );

        Objects.requireNonNull(
                idMedic, "Medicul este obligatoriu."
        );

        Objects.requireNonNull(
                idCabinet, "Cabinetul este obligatoriu."
        );

        Objects.requireNonNull(
                interval, "Intervalul este obligatoriu."
        );

        boolean programLucruValid = disponibilitateRepository
                .cautaProgramMedic(idMedic)
                .stream()
                .anyMatch(p ->
                        idCabinet.equals(p.getIdCabinet())
                                && p.contine(interval)
                );

        if (!programLucruValid) {
            return false;
        }

        boolean medicIndisponibil = disponibilitateRepository
                .cautaIndisponibilitatiMedic(idMedic)
                .stream()
                .anyMatch(i ->
                        i.getInterval().seSuprapuneCu(interval)
                );

        if (medicIndisponibil) {
            return false;
        }

        boolean cabinetIndisponibil = disponibilitateRepository
                .cautaIndisponibilitatiCabinet(idCabinet)
                .stream()
                .anyMatch(i ->
                        i.getInterval().seSuprapuneCu(interval)
                );

        if (cabinetIndisponibil) {
            return false;
        }

        boolean existaSuprapunere = programareRepository
                .toate()
                .stream()
                .filter(p ->
                        p.getStatus() == StatusProgramare.ACTIVA
                )
                .filter(p ->
                        !p.getIdProgramare().equals(
                                idProgramareExclusa
                        )
                )
                .anyMatch(p ->
                        p.getInterval().seSuprapuneCu(interval)
                                && (
                                idPacient.equals(p.getIdPacient())
                                        || idMedic.equals(p.getIdMedic())
                                        || idCabinet.equals(p.getIdCabinet())
                        )
                );

        return !existaSuprapunere;
    }

    @Override
    public synchronized Programare creeazaProgramare(
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            ServiciuMedical serviciu,
            LocalDateTime inceput,
            LocalDateTime acum
    ) {
        Programare programare = programareFactory.creeaza(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                inceput,
                acum
        );

        if (!esteDisponibil(
                idPacient,
                idMedic,
                idCabinet,
                programare.getInterval()
        )) {
            throw new IllegalStateException(
                    "Intervalul selectat nu este disponibil."
            );
        }

        return programareRepository.salveaza(programare);
    }

    @Override
    public synchronized Programare anuleazaProgramare(
            Long idProgramare,
            LocalDateTime acum
    ) {
        Objects.requireNonNull(
                acum, "Momentul curent este obligatoriu."
        );

        Programare programare = gasesteProgramare(idProgramare);

        if (!programare.getInterval().inceput().isAfter(acum)) {
            throw new IllegalStateException(
                    "Programarea a început și nu mai poate fi anulată."
            );
        }

        programare.anuleaza();

        return programareRepository.salveaza(programare);
    }

    @Override
    public synchronized Programare reprogrameazaProgramare(
            Long idProgramare,
            IntervalOrar intervalNou,
            LocalDateTime acum
    ) {
        Programare programare = gasesteProgramare(idProgramare);

        if (!verificaDisponibilitate(
                programare.getIdPacient(),
                programare.getIdMedic(),
                programare.getIdCabinet(),
                intervalNou,
                idProgramare
        )) {
            throw new IllegalStateException(
                    "Noul interval nu este disponibil."
            );
        }

        programare.reprogrameaza(intervalNou, acum);

        return programareRepository.salveaza(programare);
    }

    @Override
    public synchronized Programare reprogrameazaProgramare(
            Long idProgramare,
            Long idMedicNou,
            Long idCabinetNou,
            ServiciuMedical serviciuNou,
            LocalDateTime inceputNou,
            LocalDateTime acum
    ) {
        Programare programare = gasesteProgramare(idProgramare);

        Objects.requireNonNull(
                serviciuNou, "Serviciul medical este obligatoriu."
        );

        Objects.requireNonNull(
                inceputNou, "Începutul este obligatoriu."
        );

        IntervalOrar intervalNou;

        if (programare.getIdServiciuMedical().equals(
                serviciuNou.getIdServiciuMedical()
        )) {
            Duration durataRezervata = Duration.between(
                    programare.getInterval().inceput(),
                    programare.getInterval().sfarsit()
            );

            intervalNou = new IntervalOrar(
                    inceputNou,
                    inceputNou.plus(durataRezervata)
            );

        } else {
            intervalNou = new IntervalOrar(
                    inceputNou,
                    inceputNou.plusMinutes(
                            serviciuNou.getDurataMinute()
                    )
            );
        }

        if (!verificaDisponibilitate(
                programare.getIdPacient(),
                idMedicNou,
                idCabinetNou,
                intervalNou,
                idProgramare
        )) {
            throw new IllegalStateException(
                    "Noul interval nu este disponibil."
            );
        }

        programare.reprogrameaza(
                idMedicNou,
                idCabinetNou,
                serviciuNou,
                inceputNou,
                acum
        );

        return programareRepository.salveaza(programare);
    }

    private Programare gasesteProgramare(Long idProgramare) {
        Objects.requireNonNull(
                idProgramare, "ID-ul programării este obligatoriu."
        );

        return programareRepository
                .cautaDupaId(idProgramare)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Programarea nu există."
                ));
    }
}