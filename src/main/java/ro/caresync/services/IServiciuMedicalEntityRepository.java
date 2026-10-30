package ro.caresync.services;

import ro.caresync.domain.ServiciuMedical;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IServiciuMedicalEntityRepository {

    ServiciuMedical salveaza(ServiciuMedical serviciu);

    Optional<ServiciuMedical> cautaDupaId(UUID id);

    List<ServiciuMedical> toate();
}