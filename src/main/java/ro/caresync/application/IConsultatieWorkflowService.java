package ro.caresync.application;

import ro.caresync.domain.Consultatie;

import java.util.List;

public interface IConsultatieWorkflowService {

    Consultatie inregistreazaConsultatie(
            String token,
            Long idProgramare,
            String diagnostic,
            String tratament
    );

    List<Consultatie> vizualizeazaIstoric(
            String token,
            Long idPacient
    );
}