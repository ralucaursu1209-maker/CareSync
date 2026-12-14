package ro.caresync.services;

import ro.caresync.domain.Consultatie;

import java.util.List;
import java.util.Optional;

public interface IConsultatieEntityRepository {

    Consultatie salveaza(Consultatie consultatie);

    Optional<Consultatie> cautaDupaId(Long idConsultatie);

    Optional<Consultatie> cautaDupaProgramare(Long idProgramare);

    List<Consultatie> toate();
}