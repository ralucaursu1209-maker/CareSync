package ro.caresync.services;

import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;

import java.time.LocalDateTime;

public interface IProgramareEntityFactory {

    Programare creeaza(
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            ServiciuMedical serviciu,
            LocalDateTime inceput,
            LocalDateTime acum
    );
}