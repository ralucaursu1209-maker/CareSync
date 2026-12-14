package ro.caresync.persistence;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ro.caresync.domain.Cabinet;
import ro.caresync.services.ICabinetEntityRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@Primary
@Transactional
public class CabinetEntityRepositoryJPA
        implements ICabinetEntityRepository {

    private final CabinetJpaRepository repository;

    public CabinetEntityRepositoryJPA(
            CabinetJpaRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public synchronized Cabinet salveaza(Cabinet cabinet) {

        Objects.requireNonNull(
                cabinet,
                "Cabinetul este obligatoriu."
        );

        return repository.save(cabinet);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cabinet> cautaDupaId(Long idCabinet) {

        Objects.requireNonNull(
                idCabinet,
                "ID-ul cabinetului este obligatoriu."
        );

        return repository.findById(idCabinet);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cabinet> toate() {
        return List.copyOf(repository.findAll());
    }
}