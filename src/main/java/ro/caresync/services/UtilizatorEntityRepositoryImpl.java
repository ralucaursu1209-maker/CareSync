package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Utilizator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UtilizatorEntityRepositoryImpl
        implements IUtilizatorEntityRepository {

    private final Map<UUID, Utilizator> utilizatori =
            new LinkedHashMap<>();

    @Override
    public synchronized Utilizator salveaza(Utilizator utilizator) {
        Objects.requireNonNull(
                utilizator, "Utilizatorul este obligatoriu."
        );

        boolean emailFolosit = utilizatori.values().stream()
                .anyMatch(u ->
                        u.getEmail().valoare().equalsIgnoreCase(
                                utilizator.getEmail().valoare()
                        )
                                && !u.getId().equals(utilizator.getId())
                );

        if (emailFolosit) {
            throw new IllegalArgumentException(
                    "Adresa de email este deja folosită."
            );
        }

        Utilizator existent = utilizatori.get(utilizator.getId());

        if (existent != null
                && !existent.getClass().equals(utilizator.getClass())) {
            throw new IllegalArgumentException(
                    "Rolul unui cont existent nu poate fi schimbat "
                            + "prin înlocuirea utilizatorului."
            );
        }

        utilizatori.put(utilizator.getId(), utilizator);
        return utilizator;
    }

    @Override
    public synchronized Optional<Utilizator> cautaDupaId(UUID id) {
        Objects.requireNonNull(id, "ID-ul este obligatoriu.");
        return Optional.ofNullable(utilizatori.get(id));
    }

    @Override
    public synchronized Optional<Utilizator> cautaDupaEmail(
            AdresaEmail email
    ) {
        Objects.requireNonNull(
                email, "Adresa de email este obligatorie."
        );

        return utilizatori.values().stream()
                .filter(u -> u.getEmail().valoare()
                        .equalsIgnoreCase(email.valoare()))
                .findFirst();
    }

    @Override
    public synchronized List<Utilizator> toate() {
        return List.copyOf(utilizatori.values());
    }
}