package ro.caresync.services;

import ro.caresync.domain.PerioadaIndisponibilitate;
import ro.caresync.domain.ProgramLucruMedic;

import java.util.List;
import java.util.Optional;

public interface IDisponibilitateRepository {

    void salveazaProgramLucru(ProgramLucruMedic program);

    void salveazaIndisponibilitate(
            PerioadaIndisponibilitate indisponibilitate
    );

    List<ProgramLucruMedic> cautaProgramMedic(Long idMedic);

    List<PerioadaIndisponibilitate> cautaIndisponibilitatiMedic(
            Long idMedic
    );

    List<PerioadaIndisponibilitate> cautaIndisponibilitatiCabinet(
            Long idCabinet
    );

    Optional<ProgramLucruMedic> cautaProgramDupaId(
            Long idProgramLucru
    );

    List<ProgramLucruMedic> toateProgramele();

    Optional<PerioadaIndisponibilitate> cautaIndisponibilitateDupaId(
            Long idIndisponibilitate
    );

    boolean eliminaIndisponibilitate(
            Long idIndisponibilitate
    );
}