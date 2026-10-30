package ro.caresync.application;

import ro.caresync.domain.Consultatie;

import java.util.List;
import java.util.UUID;

public interface IConsultatieWorkflowService {

    Consultatie inregistreazaConsultatie(
            String token,
            UUID programareId,
            String diagnostic,
            String tratament
    );

    List<Consultatie> vizualizeazaIstoric(
            String token,
            UUID pacientId
    );
}