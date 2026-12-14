package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.Programare;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ProgramareEntityRepositoryImpl
        implements IProgramareEntityRepository {

    private final Map<Long, Programare> programari =
            new ConcurrentHashMap<>();

    @Override
    public Programare salveaza(Programare programare) {
        Objects.requireNonNull(
                programare, "Programarea este obligatorie."
        );

        programari.put(programare.getIdProgramare(), programare);
        return programare;
    }

    @Override
    public Optional<Programare> cautaDupaId(Long idProgramare) {
        Objects.requireNonNull(
                idProgramare, "ID-ul este obligatoriu."
        );

        return Optional.ofNullable(programari.get(idProgramare));
    }

    @Override
    public List<Programare> toate() {
        return List.copyOf(programari.values());
    }

    @Override
    public List<Programare> cautaDupaPacient(Long idPacient) {
        Objects.requireNonNull(
                idPacient, "Pacientul este obligatoriu."
        );

        return programari.values().stream()
                .filter(p -> p.getIdPacient().equals(idPacient))
                .toList();
    }

    @Override
    public List<Programare> cautaDupaMedic(Long idMedic) {
        Objects.requireNonNull(
                idMedic, "Medicul este obligatoriu."
        );

        return programari.values().stream()
                .filter(p -> p.getIdMedic().equals(idMedic))
                .toList();
    }
}