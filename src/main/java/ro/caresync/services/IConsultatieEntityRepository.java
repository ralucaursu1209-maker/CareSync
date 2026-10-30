package ro.caresync.services;

import ro.caresync.domain.Consultatie;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IConsultatieEntityRepository {

    Consultatie salveaza(Consultatie consultatie);

    Optional<Consultatie> cautaDupaId(UUID id);

    Optional<Consultatie> cautaDupaProgramare(UUID programareId);

    List<Consultatie> toate();
}