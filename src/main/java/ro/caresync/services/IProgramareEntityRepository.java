package ro.caresync.services;

import ro.caresync.domain.Programare;

import java.util.List;
import java.util.Optional;

public interface IProgramareEntityRepository {

    Programare salveaza(Programare programare);

    Optional<Programare> cautaDupaId(Long idProgramare);

    List<Programare> toate();

    List<Programare> cautaDupaPacient(Long idPacient);

    List<Programare> cautaDupaMedic(Long idMedic);
}