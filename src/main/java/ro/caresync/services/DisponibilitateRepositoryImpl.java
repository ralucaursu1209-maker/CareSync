package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.PerioadaIndisponibilitate;
import ro.caresync.domain.ProgramLucruMedic;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class DisponibilitateRepositoryImpl
        implements IDisponibilitateRepository {

    private final Map<Long, ProgramLucruMedic> programe =
            new LinkedHashMap<>();

    private final Map<Long, PerioadaIndisponibilitate> indisponibilitati =
            new LinkedHashMap<>();

    @Override
    public synchronized void salveazaProgramLucru(
            ProgramLucruMedic program
    ) {
        Objects.requireNonNull(
                program,
                "Programul de lucru este obligatoriu."
        );

        programe.put(program.getIdProgramLucru(), program);
    }

    @Override
    public synchronized void salveazaIndisponibilitate(
            PerioadaIndisponibilitate indisponibilitate
    ) {
        Objects.requireNonNull(
                indisponibilitate,
                "Perioada de indisponibilitate este obligatorie."
        );

        indisponibilitati.put(
                indisponibilitate.getIdIndisponibilitate(),
                indisponibilitate
        );
    }

    @Override
    public synchronized List<ProgramLucruMedic> cautaProgramMedic(
            Long idMedic
    ) {
        Objects.requireNonNull(
                idMedic,
                "ID-ul medicului este obligatoriu."
        );

        return programe.values()
                .stream()
                .filter(p -> idMedic.equals(p.getIdMedic()))
                .toList();
    }

    @Override
    public synchronized List<PerioadaIndisponibilitate>
    cautaIndisponibilitatiMedic(Long idMedic) {

        Objects.requireNonNull(
                idMedic,
                "ID-ul medicului este obligatoriu."
        );

        return indisponibilitati.values()
                .stream()
                .filter(i -> idMedic.equals(i.getIdMedic()))
                .toList();
    }

    @Override
    public synchronized List<PerioadaIndisponibilitate>
    cautaIndisponibilitatiCabinet(Long idCabinet) {

        Objects.requireNonNull(
                idCabinet,
                "ID-ul cabinetului este obligatoriu."
        );

        return indisponibilitati.values()
                .stream()
                .filter(i -> idCabinet.equals(i.getIdCabinet()))
                .toList();
    }

    @Override
    public synchronized Optional<ProgramLucruMedic>
    cautaProgramDupaId(Long idProgramLucru) {

        Objects.requireNonNull(
                idProgramLucru,
                "ID-ul programului de lucru este obligatoriu."
        );

        return Optional.ofNullable(
                programe.get(idProgramLucru)
        );
    }

    @Override
    public synchronized List<ProgramLucruMedic> toateProgramele() {
        return List.copyOf(programe.values());
    }

    @Override
    public synchronized Optional<PerioadaIndisponibilitate>
    cautaIndisponibilitateDupaId(Long idIndisponibilitate) {

        Objects.requireNonNull(
                idIndisponibilitate,
                "ID-ul indisponibilității este obligatoriu."
        );

        return Optional.ofNullable(
                indisponibilitati.get(idIndisponibilitate)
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

        return indisponibilitati.remove(idIndisponibilitate) != null;
    }
}