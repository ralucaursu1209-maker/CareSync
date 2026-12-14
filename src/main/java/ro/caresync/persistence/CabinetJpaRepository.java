package ro.caresync.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.caresync.domain.Cabinet;

public interface CabinetJpaRepository
        extends JpaRepository<Cabinet, Long> {
}