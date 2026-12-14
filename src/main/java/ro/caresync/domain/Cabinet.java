package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

@Entity
@Table(name = "cabinete")
@JsonRootName("cabinet")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Cabinet {

    @Id
    @Column(name = "id_cabinet")
    private Long idCabinet;

    @NotBlank
    @Column(nullable = false)
    private String denumire;

    @NotBlank
    @Column(nullable = false)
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

    @JsonProperty("idCabinet")
    public Long getIdCabinet() {
        return idCabinet;
    }

    @JsonProperty("denumire")
    public String getDenumire() {
        return denumire;
    }

    @JsonProperty("locatie")
    public String getLocatie() {
        return locatie;
    }
}