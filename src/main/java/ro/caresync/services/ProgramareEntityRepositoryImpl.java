package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.Programare;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ProgramareEntityRepositoryImpl
        implements IProgramareEntityRepository {

    private final Map<UUID, Programare> programari =
            new ConcurrentHashMap<>();

    @Override
    public Programare salveaza(Programare programare) {
        Objects.requireNonNull(
                programare, "Programarea este obligatorie."
        );

        programari.put(programare.getId(), programare);
        return programare;
    }

    @Override
    public Optional<Programare> cautaDupaId(UUID id) {
        Objects.requireNonNull(id, "ID-ul este obligatoriu.");
        return Optional.ofNullable(programari.get(id));
    }

    @Override
    public List<Programare> toate() {
        return List.copyOf(programari.values());
    }

    @Override
    public List<Programare> cautaDupaPacient(UUID pacientId) {
        Objects.requireNonNull(
                pacientId, "Pacientul este obligatoriu."
        );

        return programari.values().stream()
                .filter(p -> p.getPacientId().equals(pacientId))
                .toList();
    }

    @Override
    public List<Programare> cautaDupaMedic(UUID medicId) {
        Objects.requireNonNull(
                medicId, "Medicul este obligatoriu."
        );

        return programari.values().stream()
                .filter(p -> p.getMedicId().equals(medicId))
                .toList();
    }
}