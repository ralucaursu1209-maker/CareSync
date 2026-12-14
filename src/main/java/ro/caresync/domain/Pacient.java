package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "pacienti")
@PrimaryKeyJoinColumn(name = "id_utilizator")
@JsonRootName("pacient")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Pacient extends Utilizator {

    @NotBlank
    @Column(nullable = false)
    private String telefon;

    protected Pacient() {
    }

    public Pacient(
            Long idUtilizator,
            String nume,
            String prenume,
            AdresaEmail email,
            String hashParola,
            String telefon
    ) {
        super(idUtilizator, nume, prenume, email, hashParola);

        this.telefon = textObligatoriu(
                telefon,
                "Telefonul"
        );
    }

    @JsonProperty("telefon")
    public String getTelefon() {
        return telefon;
    }

    public void actualizeazaTelefon(String telefon) {
        this.telefon = textObligatoriu(
                telefon,
                "Telefonul"
        );
    }
}