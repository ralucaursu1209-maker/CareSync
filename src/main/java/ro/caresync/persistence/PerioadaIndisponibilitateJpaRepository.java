package ro.caresync.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.caresync.domain.PerioadaIndisponibilitate;

import java.util.List;

public interface PerioadaIndisponibilitateJpaRepository
        extends JpaRepository<PerioadaIndisponibilitate, Long> {

    List<PerioadaIndisponibilitate> findByIdMedic(Long idMedic);

    List<PerioadaIndisponibilitate> findByIdCabinet(Long idCabinet);
}