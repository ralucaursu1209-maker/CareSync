package ro.caresync.application;

import ro.caresync.domain.Cabinet;
import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.PerioadaIndisponibilitate;
import ro.caresync.domain.ProgramLucruMedic;
import ro.caresync.domain.RaportProgramari;
import ro.caresync.domain.ServiciuMedical;
import ro.caresync.domain.SumaMonetara;

public interface IAdministrareClinicaWorkflowService {

    Cabinet adaugaCabinet(
            String token,
            String denumire,
            String locatie
    );

    Cabinet modificaCabinet(
            String token,
            Long idCabinet,
            String denumire,
            String locatie
    );

    ServiciuMedical adaugaServiciuMedical(
            String token,
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    );

    ServiciuMedical modificaServiciuMedical(
            String token,
            Long idServiciuMedical,
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    );

    void dezactiveazaServiciuMedical(
            String token,
            Long idServiciuMedical
    );

    void activeazaServiciuMedical(
            String token,
            Long idServiciuMedical
    );

    ProgramLucruMedic adaugaProgramLucru(
            String token,
            Long idMedic,
            Long idCabinet,
            IntervalOrar interval
    );

    ProgramLucruMedic modificaProgramLucru(
            String token,
            Long idProgramLucru,
            Long idCabinet,
            IntervalOrar interval
    );

    PerioadaIndisponibilitate adaugaIndisponibilitateMedic(
            String token,
            Long idMedic,
            IntervalOrar interval,
            String motiv
    );

    PerioadaIndisponibilitate adaugaIndisponibilitateCabinet(
            String token,
            Long idCabinet,
            IntervalOrar interval,
            String motiv
    );

    PerioadaIndisponibilitate modificaIndisponibilitate(
            String token,
            Long idIndisponibilitate,
            IntervalOrar interval,
            String motiv
    );

    void eliminaIndisponibilitate(
            String token,
            Long idIndisponibilitate
    );

    RaportProgramari raportProgramari(
            String token,
            IntervalOrar perioada
    );

    double gradOcupareCabinet(
            String token,
            Long idCabinet,
            IntervalOrar perioada
    );
}