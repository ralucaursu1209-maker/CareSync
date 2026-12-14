package ro.caresync.persistence;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ro.caresync.domain.PerioadaIndisponibilitate;
import ro.caresync.domain.ProgramLucruMedic;
import ro.caresync.services.IDisponibilitateRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
@Primary
@Transactional
public class DisponibilitateRepositoryJPA
        implements IDisponibilitateRepository {

    private final ProgramLucruMedicJpaRepository programRepository;

    private final PerioadaIndisponibilitateJpaRepository
            indisponibilitateRepository;

    public DisponibilitateRepositoryJPA(
            ProgramLucruMedicJpaRepository programRepository,
            PerioadaIndisponibilitateJpaRepository indisponibilitateRepository
    ) {
        this.programRepository = programRepository;
        this.indisponibilitateRepository = indisponibilitateRepository;
    }

    @Override
    public synchronized void salveazaProgramLucru(
            ProgramLucruMedic program
    ) {
        Objects.requireNonNull(
                program,
                "Programul de lucru este obligatoriu."
        );

        programRepository.save(program);
    }

    @Override
    public synchronized void salveazaIndisponibilitate(
            PerioadaIndisponibilitate indisponibilitate
    ) {
        Objects.requireNonNull(
                indisponibilitate,
                "Indisponibilitatea este obligatorie."
        );

        indisponibilitateRepository.save(indisponibilitate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramLucruMedic> cautaProgramMedic(Long idMedic) {

        Objects.requireNonNull(
                idMedic,
                "ID-ul medicului este obligatoriu."
        );

        return List.copyOf(
                programRepository.findByIdMedic(idMedic)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerioadaIndisponibilitate> cautaIndisponibilitatiMedic(
            Long idMedic
    ) {
        Objects.requireNonNull(
                idMedic,
                "ID-ul medicului este obligatoriu."
        );

        return List.copyOf(
                indisponibilitateRepository.findByIdMedic(idMedic)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerioadaIndisponibilitate> cautaIndisponibilitatiCabinet(
            Long idCabinet
    ) {
        Objects.requireNonNull(
                idCabinet,
                "ID-ul cabinetului este obligatoriu."
        );

        return List.copyOf(
                indisponibilitateRepository.findByIdCabinet(idCabinet)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProgramLucruMedic> cautaProgramDupaId(
            Long idProgramLucru
    ) {
        Objects.requireNonNull(
                idProgramLucru,
                "ID-ul programului de lucru este obligatoriu."
        );

        return programRepository.findById(idProgramLucru);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramLucruMedic> toateProgramele() {

        return List.copyOf(programRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PerioadaIndisponibilitate>
    cautaIndisponibilitateDupaId(Long idIndisponibilitate) {

        Objects.requireNonNull(
                idIndisponibilitate,
                "ID-ul indisponibilității este obligatoriu."
        );

        return indisponibilitateRepository.findById(
                idIndisponibilitate
        );
    }

    @Override
    public synchronized boolean eliminaIndisponibilitate(
            Long idIndisponibilitate
    ) {
        Objects.requireNonNull(
                idIndisponibilitate,
                "ID-ul indisponibilității este obligatoriu."
        );

        if (!indisponibilitateRepository.existsById(
                idIndisponibilitate
        )) {
            return false;
        }

        indisponibilitateRepository.deleteById(
                idIndisponibilitate
        );

        return true;
    }
}