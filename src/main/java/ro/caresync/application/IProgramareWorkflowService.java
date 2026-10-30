package ro.caresync.application;

import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.Programare;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import ro.caresync.domain.Cabinet;
import ro.caresync.domain.Medic;
import ro.caresync.domain.ServiciuMedical;
public interface IProgramareWorkflowService {

    Programare creeazaProgramare(
            String token,
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            UUID serviciuMedicalId,
            LocalDateTime inceput
    );

    Programare anuleazaProgramare(
            String token,
            UUID programareId
    );

    Programare reprogrameazaProgramare(
            String token,
            UUID programareId,
            IntervalOrar intervalNou
    );

    List<Programare> vizualizeazaProgramari(String token);
    Programare reprogrameazaProgramare(
            String token,
            UUID programareId,
            UUID medicNouId,
            UUID cabinetNouId,
            UUID serviciuMedicalNouId,
            LocalDateTime inceputNou
    );
    List<Medic> mediciDisponibiliPentruSelectie(String token);

    List<Cabinet> cabinetePentruSelectie(String token);

    List<ServiciuMedical> serviciiMedicaleActive(String token);

    List<IntervalOrar> intervaleDisponibile(
            String token,
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            UUID serviciuMedicalId,
            IntervalOrar perioada
    );
}