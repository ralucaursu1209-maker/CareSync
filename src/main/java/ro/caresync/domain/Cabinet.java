package ro.caresync.domain;

import java.util.Objects;
import java.util.UUID;

public class Cabinet {

    private final UUID id;
    private String denumire;
    private String locatie;

    public Cabinet(UUID id, String denumire, String locatie) {
        this.id = Objects.requireNonNull(id, "ID-ul este obligatoriu.");
        actualizeazaInformatii(denumire, locatie);
    }

    public void actualizeazaInformatii(String denumire, String locatie) {
        String denumireValidata = textObligatoriu(denumire, "Denumirea");
        String locatieValidata = textObligatoriu(locatie, "Locația");

        this.denumire = denumireValidata;
        this.locatie = locatieValidata;
    }

    private static String textObligatoriu(String valoare, String camp) {
        if (valoare == null || valoare.isBlank()) {
            throw new IllegalArgumentException(
                    camp + " trebuie completată."
            );
        }
        return valoare.strip();
    }

    public UUID getId() {
        return id;
    }

    public String getDenumire() {
        return denumire;
    }

    public String getLocatie() {
        return locatie;
    }
}