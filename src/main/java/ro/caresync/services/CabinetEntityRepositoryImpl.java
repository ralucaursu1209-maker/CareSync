package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.Cabinet;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class CabinetEntityRepositoryImpl
        implements ICabinetEntityRepository {

    private final Map<Long, Cabinet> cabinete =
            new LinkedHashMap<>();

    @Override
    public synchronized Cabinet salveaza(Cabinet cabinet) {
        Objects.requireNonNull(
                cabinet,
                "Cabinetul este obligatoriu."
        );

        cabinete.put(cabinet.getIdCabinet(), cabinet);
        return cabinet;
    }

    @Override
    public synchronized Optional<Cabinet> cautaDupaId(Long idCabinet) {
        Objects.requireNonNull(
                idCabinet,
                "ID-ul cabinetului este obligatoriu."
        );

        return Optional.ofNullable(cabinete.get(idCabinet));
    }

    @Override
    public synchronized List<Cabinet> toate() {
        return List.copyOf(cabinete.values());
    }
}