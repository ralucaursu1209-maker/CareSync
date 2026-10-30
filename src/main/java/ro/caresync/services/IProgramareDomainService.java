package ro.caresync.services;

import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;

import java.time.LocalDateTime;
import java.util.UUID;

public interface IProgramareDomainService {

    boolean esteDisponibil(
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            IntervalOrar interval
    );

    Programare creeazaProgramare(
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            ServiciuMedical serviciu,
            LocalDateTime inceput,
            LocalDateTime acum
    );
    Programare anuleazaProgramare(
            UUID programareId,
            LocalDateTime acum
    );

    Programare reprogrameazaProgramare(
            UUID programareId,
            IntervalOrar intervalNou,
            LocalDateTime acum
    );

    Programare reprogrameazaProgramare(
            UUID programareId,
            UUID medicNouId,
            UUID cabinetNouId,
            ServiciuMedical serviciuNou,
            LocalDateTime inceputNou,
            LocalDateTime acum
    );
}