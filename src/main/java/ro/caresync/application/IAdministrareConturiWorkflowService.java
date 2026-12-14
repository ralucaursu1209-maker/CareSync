package ro.caresync.application;

import ro.caresync.domain.Administrator;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Medic;
import ro.caresync.domain.Pacient;

public interface IAdministrareConturiWorkflowService {

    Pacient creeazaPacient(
            String token,
            String nume,
            String prenume,
            AdresaEmail email,
            String parola,
            String telefon
    );

    Medic creeazaMedic(
            String token,
            String nume,
            String prenume,
            AdresaEmail email,
            String parola,
            String specializare
    );

    Administrator creeazaAdministrator(
            String token,
            String nume,
            String prenume,
            AdresaEmail email,
            String parola
    );

    void dezactiveazaCont(
            String token,
            Long idUtilizator
    );

    Pacient modificaPacient(
            String token,
            Long idPacient,
            String nume,
            String prenume,
            AdresaEmail email,
            String telefon
    );

    Medic modificaMedic(
            String token,
            Long idMedic,
            String nume,
            String prenume,
            AdresaEmail email,
            String specializare
    );

    Administrator modificaAdministrator(
            String token,
            Long idContAdministrator,
            String nume,
            String prenume,
            AdresaEmail email
    );
}