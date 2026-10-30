package ro.caresync.domain;

import java.util.Objects;
import java.util.UUID;

public abstract class Utilizator {

    private final UUID id;
    private String nume;
    private String prenume;
    private AdresaEmail email;
    private final String hashParola;
    private boolean activ;

    protected Utilizator(
            UUID id,
            String nume,
            String prenume,
            AdresaEmail email,
            String hashParola
    ) {
        this.id = Objects.requireNonNull(id, "ID-ul este obligatoriu.");
        this.nume = textObligatoriu(nume, "Numele");
        this.prenume = textObligatoriu(prenume, "Prenumele");
        this.email = Objects.requireNonNull(
                email, "Adresa de email este obligatorie."
        );
        this.hashParola = textObligatoriu(hashParola, "Hash-ul parolei");
        this.activ = true;
    }

    protected static String textObligatoriu(String valoare, String camp) {
        if (valoare == null || valoare.isBlank()) {
            throw new IllegalArgumentException(
                    camp + " trebuie completat."
            );
        }
        return valoare.strip();
    }

    public UUID getId() {
        return id;
    }

    public String getNume() {
        return nume;
    }

    public String getPrenume() {
        return prenume;
    }

    public AdresaEmail getEmail() {
        return email;
    }

    public boolean isActiv() {
        return activ;
    }

    public void dezactiveaza() {
        activ = false;
    }
    public void actualizeazaDate(
            String nume,
            String prenume,
            AdresaEmail email
    ) {
        String numeValidat = textObligatoriu(nume, "Numele");
        String prenumeValidat = textObligatoriu(prenume, "Prenumele");

        Objects.requireNonNull(
                email, "Adresa de email este obligatorie."
        );

        this.nume = numeValidat;
        this.prenume = prenumeValidat;
        this.email = email;
    }
    public String getHashParola() {
        return hashParola;
    }
}