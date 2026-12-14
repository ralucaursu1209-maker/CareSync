package ro.caresync.services;

import ro.caresync.domain.Consultatie;

import java.time.LocalDateTime;
import java.util.List;

public interface IConsultatieDomainService {

    Consultatie inregistreazaConsultatie(
            Long idProgramare,
            Long idMedic,
            LocalDateTime acum,
            String diagnostic,
            String tratament
    );

    List<Consultatie> istoricPacient(Long idPacient);
}