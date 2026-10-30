package ro.caresync.services;

import org.springframework.stereotype.Service;
import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;
import ro.caresync.domain.StatusProgramare;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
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
    public synchronized boolean esteDisponibil(
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            IntervalOrar interval
    ) {
        return verificaDisponibilitate(
                pacientId, medicId, cabinetId, interval, null
        );
    }

    private boolean verificaDisponibilitate(
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            IntervalOrar interval,
            UUID programareExclusaId
    ) {
        Objects.requireNonNull(pacientId, "Pacientul este obligatoriu.");
        Objects.requireNonNull(medicId, "Medicul este obligatoriu.");
        Objects.requireNonNull(cabinetId, "Cabinetul este obligatoriu.");
        Objects.requireNonNull(interval, "Intervalul este obligatoriu.");

        boolean inProgram = disponibilitateRepository
                .cautaProgramMedic(medicId)
                .stream()
                .anyMatch(program ->
                        cabinetId.equals(program.getCabinetId())
                                && program.contine(interval)
                );

        if (!inProgram) {
            return false;
        }

        boolean medicIndisponibil = disponibilitateRepository
                .cautaIndisponibilitatiMedic(medicId)
                .stream()
                .anyMatch(perioada ->
                        perioada.getInterval().seSuprapuneCu(interval)
                );

        boolean cabinetIndisponibil = disponibilitateRepository
                .cautaIndisponibilitatiCabinet(cabinetId)
                .stream()
                .anyMatch(perioada ->
                        perioada.getInterval().seSuprapuneCu(interval)
                );

        if (medicIndisponibil || cabinetIndisponibil) {
            return false;
        }

        boolean existaSuprapunere = programareRepository.toate()
                .stream()
                .filter(p -> !p.getId().equals(programareExclusaId))
                .filter(p -> p.getStatus() != StatusProgramare.ANULATA)
                .filter(p -> p.getInterval().seSuprapuneCu(interval))
                .anyMatch(p ->
                        pacientId.equals(p.getPacientId())
                                || medicId.equals(p.getMedicId())
                                || cabinetId.equals(p.getCabinetId())
                );

        return !existaSuprapunere;
    }

    @Override
    public synchronized Programare creeazaProgramare(
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            ServiciuMedical serviciu,
            LocalDateTime inceput,
            LocalDateTime acum
    ) {
        Programare programare = programareFactory.creeaza(
                pacientId,
                medicId,
                cabinetId,
                serviciu,
                inceput,
                acum
        );

        if (!esteDisponibil(
                pacientId,
                medicId,
                cabinetId,
                programare.getInterval()
        )) {
            throw new IllegalStateException(
                    "Medicul, cabinetul sau pacientul nu este disponibil."
            );
        }

        return programareRepository.salveaza(programare);
    }

    @Override
    public synchronized Programare anuleazaProgramare(
            UUID programareId,
            LocalDateTime acum
    ) {
        Objects.requireNonNull(
                acum, "Momentul curent este obligatoriu."
        );

        Programare programare = gasesteProgramare(programareId);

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
            UUID programareId,
            IntervalOrar intervalNou,
            LocalDateTime acum
    ) {
        Objects.requireNonNull(
                intervalNou, "Intervalul este obligatoriu."
        );
        Objects.requireNonNull(
                acum, "Momentul curent este obligatoriu."
        );

        Programare programare = gasesteProgramare(programareId);

        if (programare.getStatus() != StatusProgramare.ACTIVA) {
            throw new IllegalStateException(
                    "Numai programările active pot fi reprogramate."
            );
        }

        if (!programare.getInterval().inceput().isAfter(acum)
                || !intervalNou.inceput().isAfter(acum)) {
            throw new IllegalStateException(
                    "Reprogramarea necesită intervale viitoare."
            );
        }

        boolean disponibil = verificaDisponibilitate(
                programare.getPacientId(),
                programare.getMedicId(),
                programare.getCabinetId(),
                intervalNou,
                programare.getId()
        );

        if (!disponibil) {
            throw new IllegalStateException(
                    "Noul interval nu este disponibil."
            );
        }

        programare.reprogrameaza(intervalNou, acum);
        return programareRepository.salveaza(programare);
    }

    private Programare gasesteProgramare(UUID programareId) {
        Objects.requireNonNull(
                programareId, "ID-ul programării este obligatoriu."
        );

        return programareRepository.cautaDupaId(programareId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Programarea nu există."
                ));
    }
    @Override
    public synchronized Programare reprogrameazaProgramare(
            UUID programareId,
            UUID medicNouId,
            UUID cabinetNouId,
            ServiciuMedical serviciuNou,
            LocalDateTime inceputNou,
            LocalDateTime acum
    ) {
        Programare programare = gasesteProgramare(programareId);

        /*
         * Construim o copie pentru validare.
         * Programarea originală rămâne neschimbată
         * dacă datele sau disponibilitatea nu sunt valide.
         */
        Programare candidat = new Programare(
                programare.getId(),
                programare.getPacientId(),
                programare.getMedicId(),
                programare.getCabinetId(),
                programare.getServiciuMedicalId(),
                programare.getInterval(),
                programare.getTarifRezervat(),
                programare.getInterval().inceput().minusNanos(1)
        );

        if (programare.getStatus() != StatusProgramare.ACTIVA) {
            throw new IllegalStateException(
                    "Numai programările active pot fi reprogramate."
            );
        }

        candidat.reprogrameaza(
                medicNouId,
                cabinetNouId,
                serviciuNou,
                inceputNou,
                acum
        );

        boolean disponibil = verificaDisponibilitate(
                candidat.getPacientId(),
                candidat.getMedicId(),
                candidat.getCabinetId(),
                candidat.getInterval(),
                programare.getId()
        );

        if (!disponibil) {
            throw new IllegalStateException(
                    "Noul medic, cabinet sau interval nu este disponibil."
            );
        }

        programare.reprogrameaza(
                medicNouId,
                cabinetNouId,
                serviciuNou,
                inceputNou,
                acum
        );

        return programareRepository.salveaza(programare);
    }
}