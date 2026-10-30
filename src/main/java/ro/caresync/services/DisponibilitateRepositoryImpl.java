package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.PerioadaIndisponibilitate;
import ro.caresync.domain.ProgramLucruMedic;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class DisponibilitateRepositoryImpl
        implements IDisponibilitateRepository {

    private final Map<UUID, ProgramLucruMedic> programe =
            new ConcurrentHashMap<>();

    private final Map<UUID, PerioadaIndisponibilitate> indisponibilitati =
            new ConcurrentHashMap<>();

    @Override
    public void salveazaProgramLucru(ProgramLucruMedic program) {
        Objects.requireNonNull(
                program, "Programul de lucru este obligatoriu."
        );

        programe.put(program.getId(), program);
    }

    @Override
    public void salveazaIndisponibilitate(
            PerioadaIndisponibilitate indisponibilitate
    ) {
        Objects.requireNonNull(
                indisponibilitate,
                "Perioada de indisponibilitate este obligatorie."
        );

        indisponibilitati.put(
                indisponibilitate.getId(), indisponibilitate
        );
    }

    @Override
    public List<ProgramLucruMedic> cautaProgramMedic(UUID medicId) {
        Objects.requireNonNull(
                medicId, "ID-ul medicului este obligatoriu."
        );

        return programe.values().stream()
                .filter(program -> medicId.equals(program.getMedicId()))
                .toList();
    }

    @Override
    public List<PerioadaIndisponibilitate> cautaIndisponibilitatiMedic(
            UUID medicId
    ) {
        Objects.requireNonNull(
                medicId, "ID-ul medicului este obligatoriu."
        );

        return indisponibilitati.values().stream()
                .filter(perioada -> medicId.equals(perioada.getMedicId()))
                .toList();
    }

    @Override
    public List<PerioadaIndisponibilitate> cautaIndisponibilitatiCabinet(
            UUID cabinetId
    ) {
        Objects.requireNonNull(
                cabinetId, "ID-ul cabinetului este obligatoriu."
        );

        return indisponibilitati.values().stream()
                .filter(perioada -> cabinetId.equals(perioada.getCabinetId()))
                .toList();
    }

    @Override
    public Optional<ProgramLucruMedic> cautaProgramDupaId(
            UUID programId
    ) {
        Objects.requireNonNull(
                programId, "ID-ul programului este obligatoriu."
        );

        return Optional.ofNullable(programe.get(programId));
    }

    @Override
    public List<ProgramLucruMedic> toateProgramele() {
        return List.copyOf(programe.values());
    }

    @Override
    public Optional<PerioadaIndisponibilitate> cautaIndisponibilitateDupaId(
            UUID indisponibilitateId
    ) {
        Objects.requireNonNull(
                indisponibilitateId,
                "ID-ul indisponibilității este obligatoriu."
        );

        return Optional.ofNullable(
                indisponibilitati.get(indisponibilitateId)
        );
    }

    @Override
    public boolean eliminaIndisponibilitate(
            UUID indisponibilitateId
    ) {
        Objects.requireNonNull(
                indisponibilitateId,
                "ID-ul indisponibilității este obligatoriu."
        );

        return indisponibilitati.remove(indisponibilitateId) != null;
    }
}