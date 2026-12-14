package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Objects;

@Entity
@Table(name = "servicii_medicale")
@JsonRootName("serviciuMedical")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ServiciuMedical {

    @Id
    @Column(name = "id_serviciu_medical")
    private Long idServiciuMedical;

    @NotBlank
    @Column(nullable = false)
    private String denumire;

    @Positive
    @Column(name = "durata_minute", nullable = false)
    private int durataMinute;

    @NotNull
    @Embedded
    private SumaMonetara tarif;

    @Column(nullable = false)
    private boolean activ;

    protected ServiciuMedical() {
    }

    public ServiciuMedical(
            Long idServiciuMedical,
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    ) {
        this.idServiciuMedical = Objects.requireNonNull(
                idServiciuMedical,
                "ID-ul serviciului medical este obligatoriu."
        );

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

        Objects.requireNonNull(
                tarif,
                "Tariful este obligatoriu."
        );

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

    @JsonProperty("idServiciuMedical")
    public Long getIdServiciuMedical() {
        return idServiciuMedical;
    }

    @JsonProperty("denumire")
    public String getDenumire() {
        return denumire;
    }

    @JsonProperty("durataMinute")
    public int getDurataMinute() {
        return durataMinute;
    }

    @JsonProperty("tarif")
    public SumaMonetara getTarif() {
        return tarif;
    }

    @JsonProperty("activ")
    public boolean isActiv() {
        return activ;
    }
}