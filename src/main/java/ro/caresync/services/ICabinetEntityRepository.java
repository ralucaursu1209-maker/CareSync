package ro.caresync.services;

import ro.caresync.domain.Cabinet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ICabinetEntityRepository {

    Cabinet salveaza(Cabinet cabinet);

    Optional<Cabinet> cautaDupaId(UUID id);

    List<Cabinet> toate();
}