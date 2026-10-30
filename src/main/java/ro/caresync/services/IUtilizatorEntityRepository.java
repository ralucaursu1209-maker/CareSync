package ro.caresync.services;

import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Utilizator;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IUtilizatorEntityRepository {

    Utilizator salveaza(Utilizator utilizator);

    Optional<Utilizator> cautaDupaId(UUID id);

    Optional<Utilizator> cautaDupaEmail(AdresaEmail email);

    List<Utilizator> toate();
}