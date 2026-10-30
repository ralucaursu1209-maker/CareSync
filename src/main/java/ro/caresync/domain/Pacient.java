package ro.caresync.domain;

import java.util.UUID;

public class Pacient extends Utilizator {

    private String telefon;

    public Pacient(
            UUID id,
            String nume,
            String prenume,
            AdresaEmail email,
            String hashParola,
            String telefon
    ) {
        super(id, nume, prenume, email, hashParola);
        this.telefon = textObligatoriu(telefon, "Telefonul");
    }

    public String getTelefon() {
        return telefon;
    }

    public void actualizeazaTelefon(String telefon) {
        this.telefon = textObligatoriu(telefon, "Telefonul");
    }
}