package ro.caresync.persistence;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ro.caresync.domain.Programare;
import ro.caresync.services.IProgramareEntityRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@Primary
@Transactional
public class ProgramareEntityRepositoryJPA
        implements IProgramareEntityRepository {

    private final ProgramareJpaRepository repository;

    public ProgramareEntityRepositoryJPA(
            ProgramareJpaRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public synchronized Programare salveaza(Programare programare) {

        Objects.requireNonNull(
                programare,
                "Programarea este obligatorie."
        );

        return repository.save(programare);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Programare> cautaDupaId(Long idProgramare) {

        Objects.requireNonNull(
                idProgramare,
                "ID-ul programării este obligatoriu."
        );

        return repository.findById(idProgramare);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Programare> toate() {
        return List.copyOf(repository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Programare> cautaDupaPacient(Long idPacient) {

        Objects.requireNonNull(
                idPacient,
                "ID-ul pacientului este obligatoriu."
        );

        return List.copyOf(
                repository.findByIdPacient(idPacient)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Programare> cautaDupaMedic(Long idMedic) {

        Objects.requireNonNull(
                idMedic,
                "ID-ul medicului este obligatoriu."
        );

        return List.copyOf(
                repository.findByIdMedic(idMedic)
        );
    }
}