package ro.caresync.services;

import ro.caresync.domain.Consultatie;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface IConsultatieDomainService {

    Consultatie inregistreazaConsultatie(
            UUID programareId,
            UUID medicId,
            LocalDateTime acum,
            String diagnostic,
            String tratament
    );

    List<Consultatie> istoricPacient(UUID pacientId);
}