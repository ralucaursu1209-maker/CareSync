package ro.caresync.services;

import org.springframework.stereotype.Repository;
import ro.caresync.domain.ServiciuMedical;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class ServiciuMedicalEntityRepositoryImpl
        implements IServiciuMedicalEntityRepository {

    private final Map<Long, ServiciuMedical> servicii =
            new LinkedHashMap<>();

    @Override
    public synchronized ServiciuMedical salveaza(
            ServiciuMedical serviciu
    ) {
        Objects.requireNonNull(
                serviciu, "Serviciul medical este obligatoriu."
        );

        servicii.put(serviciu.getIdServiciuMedical(), serviciu);
        return serviciu;
    }

    @Override
    public synchronized Optional<ServiciuMedical> cautaDupaId(
            Long idServiciuMedical
    ) {
        Objects.requireNonNull(
                idServiciuMedical, "ID-ul serviciului medical este obligatoriu."
        );

        return Optional.ofNullable(servicii.get(idServiciuMedical));
    }

    @Override
    public synchronized List<ServiciuMedical> toate() {
        return List.copyOf(servicii.values());
    }
}