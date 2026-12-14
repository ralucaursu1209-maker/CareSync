package ro.caresync.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.caresync.domain.ServiciuMedical;

public interface ServiciuMedicalJpaRepository
        extends JpaRepository<ServiciuMedical, Long> {
}