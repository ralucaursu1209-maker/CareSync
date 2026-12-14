package ro.caresync.services;

import ro.caresync.domain.ServiciuMedical;

import java.util.List;
import java.util.Optional;

public interface IServiciuMedicalEntityRepository {

    ServiciuMedical salveaza(ServiciuMedical serviciu);

    Optional<ServiciuMedical> cautaDupaId(Long idServiciuMedical);

    List<ServiciuMedical> toate();
}