package ro.caresync.domain;

import java.util.UUID;

public class Medic extends Utilizator {

    private String specializare;

    public Medic(
            UUID id,
            String nume,
            String prenume,
            AdresaEmail email,
            String hashParola,
            String specializare
    ) {
        super(id, nume, prenume, email, hashParola);
        this.specializare = textObligatoriu(
                specializare, "Specializarea"
        );
    }

    public String getSpecializare() {
        return specializare;
    }

    public void actualizeazaSpecializare(String specializare) {
        this.specializare = textObligatoriu(
                specializare, "Specializarea"
        );
    }
}