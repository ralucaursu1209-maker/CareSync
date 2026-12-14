package ro.caresync.application;

import ro.caresync.domain.Cabinet;
import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.Medic;
import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;

import java.time.LocalDateTime;
import java.util.List;

public interface IProgramareWorkflowService {

    Programare creeazaProgramare(
            String token,
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            Long idServiciuMedical,
            LocalDateTime inceput
    );

    Programare anuleazaProgramare(
            String token,
            Long idProgramare
    );

    Programare reprogrameazaProgramare(
            String token,
            Long idProgramare,
            IntervalOrar intervalNou
    );

    Programare reprogrameazaProgramare(
            String token,
            Long idProgramare,
            Long idMedicNou,
            Long idCabinetNou,
            Long idServiciuMedicalNou,
            LocalDateTime inceputNou
    );

    List<Programare> vizualizeazaProgramari(String token);

    List<Medic> mediciDisponibiliPentruSelectie(String token);

    List<Cabinet> cabinetePentruSelectie(String token);

    List<ServiciuMedical> serviciiMedicaleActive(String token);

    List<IntervalOrar> intervaleDisponibile(
            String token,
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            Long idServiciuMedical,
            IntervalOrar perioada
    );
}