package ro.caresync.persistence;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ro.caresync.domain.Consultatie;
import ro.caresync.services.IConsultatieEntityRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@Primary
@Transactional
public class ConsultatieEntityRepositoryJPA
        implements IConsultatieEntityRepository {

    private final ConsultatieJpaRepository repository;

    public ConsultatieEntityRepositoryJPA(
            ConsultatieJpaRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public synchronized Consultatie salveaza(Consultatie consultatie) {

        Objects.requireNonNull(
                consultatie,
                "Consultația este obligatorie."
        );

        return repository.save(consultatie);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Consultatie> cautaDupaId(Long idConsultatie) {

        Objects.requireNonNull(
                idConsultatie,
                "ID-ul consultației este obligatoriu."
        );

        return repository.findById(idConsultatie);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Consultatie> cautaDupaProgramare(
            Long idProgramare
    ) {
        Objects.requireNonNull(
                idProgramare,
                "ID-ul programării este obligatoriu."
        );

        return repository.findByIdProgramare(idProgramare);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Consultatie> toate() {
        return List.copyOf(repository.findAll());
    }
}