package ro.caresync.services;

import ro.caresync.domain.Programare;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IProgramareEntityRepository {

    Programare salveaza(Programare programare);

    Optional<Programare> cautaDupaId(UUID id);

    List<Programare> toate();

    List<Programare> cautaDupaPacient(UUID pacientId);

    List<Programare> cautaDupaMedic(UUID medicId);
}