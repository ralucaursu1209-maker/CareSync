package ro.caresync.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

@Entity
@Table(name = "cabinete")
public class Cabinet {

    @Id
    @Column(name = "id_cabinet")
    private Long idCabinet;

    @NotBlank
    @Column(name = "denumire", nullable = false)
    private String denumire;

    @NotBlank
    @Column(name = "locatie", nullable = false)
    private String locatie;

    protected Cabinet() {
    }

    public Cabinet(
            Long idCabinet,
            String denumire,
            String locatie
    ) {
        this.idCabinet = Objects.requireNonNull(
                idCabinet,
                "ID-ul cabinetului este obligatoriu."
        );

        actualizeazaInformatii(denumire, locatie);
    }

    public void actualizeazaInformatii(
            String denumire,
            String locatie
    ) {
        String denumireValidata =
                textObligatoriu(denumire, "Denumirea");

        String locatieValidata =
                textObligatoriu(locatie, "Locația");

        this.denumire = denumireValidata;
        this.locatie = locatieValidata;
    }

    private static String textObligatoriu(
            String valoare,
            String camp
    ) {
        if (valoare == null || valoare.isBlank()) {
            throw new IllegalArgumentException(
                    camp + " trebuie completată."
            );
        }

        return valoare.strip();
    }

    public Long getIdCabinet() {
        return idCabinet;
    }

    public String getDenumire() {
        return denumire;
    }

    public String getLocatie() {
        return locatie;
    }
}