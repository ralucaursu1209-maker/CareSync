package ro.caresync.persistence;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ro.caresync.domain.ServiciuMedical;
import ro.caresync.services.IServiciuMedicalEntityRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@Primary
@Transactional
public class ServiciuMedicalEntityRepositoryJPA
        implements IServiciuMedicalEntityRepository {

    private final ServiciuMedicalJpaRepository repository;

    public ServiciuMedicalEntityRepositoryJPA(
            ServiciuMedicalJpaRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public synchronized ServiciuMedical salveaza(
            ServiciuMedical serviciu
    ) {
        Objects.requireNonNull(
                serviciu,
                "Serviciul medical este obligatoriu."
        );

        return repository.save(serviciu);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ServiciuMedical> cautaDupaId(
            Long idServiciuMedical
    ) {
        Objects.requireNonNull(
                idServiciuMedical,
                "ID-ul serviciului medical este obligatoriu."
        );

        return repository.findById(idServiciuMedical);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiciuMedical> toate() {
        return List.copyOf(repository.findAll());
    }
}