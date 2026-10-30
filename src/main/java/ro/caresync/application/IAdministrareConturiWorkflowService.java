package ro.caresync.application;

import ro.caresync.domain.Administrator;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Medic;
import ro.caresync.domain.Pacient;

import java.util.UUID;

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
            UUID utilizatorId
    );

    Pacient modificaPacient(
            String token,
            UUID pacientId,
            String nume,
            String prenume,
            AdresaEmail email,
            String telefon
    );

    Medic modificaMedic(
            String token,
            UUID medicId,
            String nume,
            String prenume,
            AdresaEmail email,
            String specializare
    );

    Administrator modificaAdministrator(
            String token,
            UUID contAdministratorId,
            String nume,
            String prenume,
            AdresaEmail email
    );
}