package ro.caresync.services;

import ro.caresync.domain.PerioadaIndisponibilitate;
import ro.caresync.domain.ProgramLucruMedic;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IDisponibilitateRepository {

    void salveazaProgramLucru(ProgramLucruMedic program);

    void salveazaIndisponibilitate(
            PerioadaIndisponibilitate indisponibilitate
    );

    List<ProgramLucruMedic> cautaProgramMedic(UUID medicId);

    List<PerioadaIndisponibilitate> cautaIndisponibilitatiMedic(
            UUID medicId
    );

    List<PerioadaIndisponibilitate> cautaIndisponibilitatiCabinet(
            UUID cabinetId
    );

    Optional<ProgramLucruMedic> cautaProgramDupaId(
            UUID programId
    );

    List<ProgramLucruMedic> toateProgramele();

    Optional<PerioadaIndisponibilitate> cautaIndisponibilitateDupaId(
            UUID indisponibilitateId
    );

    boolean eliminaIndisponibilitate(
            UUID indisponibilitateId
    );
}