package ro.caresync.domain;

import java.util.UUID;

public class Administrator extends Utilizator {

    public Administrator(
            UUID id,
            String nume,
            String prenume,
            AdresaEmail email,
            String hashParola
    ) {
        super(id, nume, prenume, email, hashParola);
    }
}