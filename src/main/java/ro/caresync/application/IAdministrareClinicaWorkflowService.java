package ro.caresync.application;

import ro.caresync.domain.Cabinet;
import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.PerioadaIndisponibilitate;
import ro.caresync.domain.ProgramLucruMedic;
import ro.caresync.domain.ServiciuMedical;
import ro.caresync.domain.SumaMonetara;
import ro.caresync.domain.RaportProgramari;

import java.util.UUID;

public interface IAdministrareClinicaWorkflowService {

    Cabinet adaugaCabinet(
            String token,
            String denumire,
            String locatie
    );

    Cabinet modificaCabinet(
            String token,
            UUID cabinetId,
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
            UUID serviciuId,
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    );

    void dezactiveazaServiciuMedical(
            String token,
            UUID serviciuId
    );

    void activeazaServiciuMedical(
            String token,
            UUID serviciuId
    );

    ProgramLucruMedic adaugaProgramLucru(
            String token,
            UUID medicId,
            UUID cabinetId,
            IntervalOrar interval
    );

    ProgramLucruMedic modificaProgramLucru(
            String token,
            UUID programId,
            UUID cabinetId,
            IntervalOrar interval
    );

    PerioadaIndisponibilitate adaugaIndisponibilitateMedic(
            String token,
            UUID medicId,
            IntervalOrar interval,
            String motiv
    );

    PerioadaIndisponibilitate adaugaIndisponibilitateCabinet(
            String token,
            UUID cabinetId,
            IntervalOrar interval,
            String motiv
    );

    PerioadaIndisponibilitate modificaIndisponibilitate(
            String token,
            UUID indisponibilitateId,
            IntervalOrar interval,
            String motiv
    );

    void eliminaIndisponibilitate(
            String token,
            UUID indisponibilitateId
    );

    RaportProgramari raportProgramari(
            String token,
            IntervalOrar perioada
    );

    double gradOcupareCabinet(
            String token,
            UUID cabinetId,
            IntervalOrar perioada
    );
}