package ro.caresync.persistence;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Utilizator;
import ro.caresync.services.IUtilizatorEntityRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@Primary
@Transactional
public class UtilizatorEntityRepositoryJPA
        implements IUtilizatorEntityRepository {

    private final UtilizatorJpaRepository repository;

    public UtilizatorEntityRepositoryJPA(
            UtilizatorJpaRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public synchronized Utilizator salveaza(
            Utilizator utilizator
    ) {
        Objects.requireNonNull(
                utilizator,
                "Utilizatorul este obligatoriu."
        );

        boolean emailExistent =
                repository.existaEmailLaAltUtilizator(
                        utilizator.getEmail().valoare(),
                        utilizator.getIdUtilizator()
                );

        if (emailExistent) {
            throw new IllegalArgumentException(
                    "Adresa de email este deja utilizată."
            );
        }

        Optional<Utilizator> utilizatorExistent =
                repository.findById(
                        utilizator.getIdUtilizator()
                );

        if (utilizatorExistent.isPresent()
                && !utilizatorExistent.get().getClass()
                .equals(utilizator.getClass())) {

            throw new IllegalArgumentException(
                    "Rolul utilizatorului nu poate fi modificat."
            );
        }

        return repository.save(utilizator);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Utilizator> cautaDupaId(
            Long idUtilizator
    ) {
        Objects.requireNonNull(
                idUtilizator,
                "ID-ul utilizatorului este obligatoriu."
        );

        return repository.findById(idUtilizator);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Utilizator> cautaDupaEmail(
            AdresaEmail email
    ) {
        Objects.requireNonNull(
                email,
                "Adresa de email este obligatorie."
        );

        return repository.cautaDupaEmail(email.valoare());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Utilizator> toate() {
        return List.copyOf(repository.findAll());
    }
}