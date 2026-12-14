package ro.caresync.services;

import ro.caresync.domain.Cabinet;

import java.util.List;
import java.util.Optional;

public interface ICabinetEntityRepository {

    Cabinet salveaza(Cabinet cabinet);

    Optional<Cabinet> cautaDupaId(Long idCabinet);

    List<Cabinet> toate();
}