package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.Consultatie;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ConsultatieEntityRepositoryImpl
        implements IConsultatieEntityRepository {

    private final Map<UUID, Consultatie> consultatii =
            new LinkedHashMap<>();

    @Override
    public synchronized Consultatie salveaza(Consultatie consultatie) {
        Objects.requireNonNull(
                consultatie, "Consultația este obligatorie."
        );

        Consultatie existenta = consultatii.get(consultatie.getId());

        if (existenta != null
                && !existenta.getProgramareId()
                .equals(consultatie.getProgramareId())) {
            throw new IllegalStateException(
                    "Consultația nu poate fi mutată la altă programare."
            );
        }

        boolean programareOcupata = consultatii.values().stream()
                .anyMatch(c ->
                        c.getProgramareId()
                                .equals(consultatie.getProgramareId())
                                && !c.getId().equals(consultatie.getId())
                );

        if (programareOcupata) {
            throw new IllegalStateException(
                    "Programarea are deja o consultație înregistrată."
            );
        }

        consultatii.put(consultatie.getId(), consultatie);
        return consultatie;
    }

    @Override
    public synchronized Optional<Consultatie> cautaDupaId(UUID id) {
        Objects.requireNonNull(id, "ID-ul este obligatoriu.");
        return Optional.ofNullable(consultatii.get(id));
    }

    @Override
    public synchronized Optional<Consultatie> cautaDupaProgramare(
            UUID programareId
    ) {
        Objects.requireNonNull(
                programareId, "ID-ul programării este obligatoriu."
        );

        return consultatii.values().stream()
                .filter(c -> programareId.equals(c.getProgramareId()))
                .findFirst();
    }

    @Override
    public synchronized List<Consultatie> toate() {
        return List.copyOf(consultatii.values());
    }
}