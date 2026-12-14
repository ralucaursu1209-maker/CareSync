package ro.caresync.services;

import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;

import java.time.LocalDateTime;

public interface IProgramareDomainService {

    boolean esteDisponibil(
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            IntervalOrar interval
    );

    Programare creeazaProgramare(
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            ServiciuMedical serviciu,
            LocalDateTime inceput,
            LocalDateTime acum
    );

    Programare anuleazaProgramare(
            Long idProgramare,
            LocalDateTime acum
    );

    Programare reprogrameazaProgramare(
            Long idProgramare,
            IntervalOrar intervalNou,
            LocalDateTime acum
    );

    Programare reprogrameazaProgramare(
            Long idProgramare,
            Long idMedicNou,
            Long idCabinetNou,
            ServiciuMedical serviciuNou,
            LocalDateTime inceputNou,
            LocalDateTime acum
    );
}