package ro.caresync.domain;

import java.util.Objects;
import java.util.UUID;

public class ServiciuMedical {

    private final UUID id;
    private String denumire;
    private int durataMinute;
    private SumaMonetara tarif;
    private boolean activ;

    public ServiciuMedical(
            UUID id,
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    ) {
        this.id = Objects.requireNonNull(id, "ID-ul este obligatoriu.");
        actualizeaza(denumire, durataMinute, tarif);
        this.activ = true;
    }

    public void actualizeaza(
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    ) {
        if (denumire == null || denumire.isBlank()) {
            throw new IllegalArgumentException(
                    "Denumirea este obligatorie."
            );
        }

        if (durataMinute <= 0) {
            throw new IllegalArgumentException(
                    "Durata trebuie să fie mai mare decât zero."
            );
        }

        Objects.requireNonNull(tarif, "Tariful este obligatoriu.");

        this.denumire = denumire.strip();
        this.durataMinute = durataMinute;
        this.tarif = tarif;
    }

    public void dezactiveaza() {
        activ = false;
    }

    public void activeaza() {
        activ = true;
    }

    public UUID getId() {
        return id;
    }

    public String getDenumire() {
        return denumire;
    }

    public int getDurataMinute() {
        return durataMinute;
    }

    public SumaMonetara getTarif() {
        return tarif;
    }

    public boolean isActiv() {
        return activ;
    }
}