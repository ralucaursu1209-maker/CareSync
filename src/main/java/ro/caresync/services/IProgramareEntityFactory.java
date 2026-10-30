package ro.caresync.services;

import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;

import java.time.LocalDateTime;
import java.util.UUID;

public interface IProgramareEntityFactory {

    Programare creeaza(
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            ServiciuMedical serviciu,
            LocalDateTime inceput,
            LocalDateTime acum
    );
}