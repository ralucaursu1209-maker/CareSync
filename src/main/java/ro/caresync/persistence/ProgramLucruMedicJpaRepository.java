package ro.caresync.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.caresync.domain.ProgramLucruMedic;

import java.util.List;

public interface ProgramLucruMedicJpaRepository
        extends JpaRepository<ProgramLucruMedic, Long> {

    List<ProgramLucruMedic> findByIdMedic(Long idMedic);
}