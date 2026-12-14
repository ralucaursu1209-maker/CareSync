package ro.caresync.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.caresync.domain.Programare;

import java.util.List;

public interface ProgramareJpaRepository
        extends JpaRepository<Programare, Long> {

    List<Programare> findByIdPacient(Long idPacient);

    List<Programare> findByIdMedic(Long idMedic);
}