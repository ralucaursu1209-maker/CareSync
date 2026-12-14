package ro.caresync.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.caresync.domain.Consultatie;

import java.util.Optional;

public interface ConsultatieJpaRepository
        extends JpaRepository<Consultatie, Long> {

    Optional<Consultatie> findByIdProgramare(Long idProgramare);
}