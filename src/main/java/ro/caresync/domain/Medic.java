package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "medici")
@PrimaryKeyJoinColumn(name = "id_utilizator")
@JsonRootName("medic")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Medic extends Utilizator {

    @NotBlank
    @Column(nullable = false)
    private String specializare;

    protected Medic() {
    }

    public Medic(
            Long idUtilizator,
            String nume,
            String prenume,
            AdresaEmail email,
            String hashParola,
            String specializare
    ) {
        super(idUtilizator, nume, prenume, email, hashParola);

        this.specializare = textObligatoriu(
                specializare,
                "Specializarea"
        );
    }

    @JsonProperty("specializare")
    public String getSpecializare() {
        return specializare;
    }

    public void actualizeazaSpecializare(String specializare) {
        this.specializare = textObligatoriu(
                specializare,
                "Specializarea"
        );
    }
}