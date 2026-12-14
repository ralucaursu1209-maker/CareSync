package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.Consultatie;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class ConsultatieEntityRepositoryImpl
        implements IConsultatieEntityRepository {

    private final Map<Long, Consultatie> consultatii =
            new LinkedHashMap<>();

    @Override
    public synchronized Consultatie salveaza(Consultatie consultatie) {
        Objects.requireNonNull(
                consultatie,
                "Consultația este obligatorie."
        );

        Consultatie existenta = consultatii.get(
                consultatie.getIdConsultatie()
        );

        if (existenta != null
                && !existenta.getIdProgramare()
                .equals(consultatie.getIdProgramare())) {
            throw new IllegalStateException(
                    "Consultația nu poate fi mutată la altă programare."
            );
        }

        boolean programareOcupata = consultatii.values()
                .stream()
                .anyMatch(c ->
                        c.getIdProgramare()
                                .equals(consultatie.getIdProgramare())
                                && !c.getIdConsultatie()
                                .equals(consultatie.getIdConsultatie())
                );

        if (programareOcupata) {
            throw new IllegalStateException(
                    "Programarea are deja o consultație înregistrată."
            );
        }

        consultatii.put(
                consultatie.getIdConsultatie(),
                consultatie
        );

        return consultatie;
    }

    @Override
    public synchronized Optional<Consultatie> cautaDupaId(
            Long idConsultatie
    ) {
        Objects.requireNonNull(
                idConsultatie,
                "ID-ul consultației este obligatoriu."
        );

        return Optional.ofNullable(
                consultatii.get(idConsultatie)
        );
    }

    @Override
    public synchronized Optional<Consultatie> cautaDupaProgramare(
            Long idProgramare
    ) {
        Objects.requireNonNull(
                idProgramare,
                "ID-ul programării este obligatoriu."
        );

        return consultatii.values()
                .stream()
                .filter(c -> idProgramare.equals(c.getIdProgramare()))
                .findFirst();
    }

    @Override
    public synchronized List<Consultatie> toate() {
        return List.copyOf(consultatii.values());
    }
}