package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

@Entity
@Table(name = "utilizatori")
@Inheritance(strategy = InheritanceType.JOINED)
@JsonRootName("utilizator")
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class Utilizator {

    @Id
    @Column(name = "id_utilizator")
    private Long idUtilizator;

    @NotBlank
    @Column(nullable = false)
    private String nume;

    @NotBlank
    @Column(nullable = false)
    private String prenume;

    @NotNull
    @Embedded
    private AdresaEmail email;

    @JsonIgnore
    @NotBlank
    @Column(nullable = false)
    private String hashParola;

    @Column(nullable = false)
    private boolean activ;

    protected Utilizator() {
    }

    protected Utilizator(
            Long idUtilizator,
            String nume,
            String prenume,
            AdresaEmail email,
            String hashParola
    ) {
        this.idUtilizator = Objects.requireNonNull(
                idUtilizator,
                "ID-ul utilizatorului este obligatoriu."
        );

        this.nume = textObligatoriu(nume, "Numele");
        this.prenume = textObligatoriu(prenume, "Prenumele");

        this.email = Objects.requireNonNull(
                email,
                "Adresa de email este obligatorie."
        );

        this.hashParola = textObligatoriu(
                hashParola,
                "Hash-ul parolei"
        );

        this.activ = true;
    }

    protected static String textObligatoriu(
            String valoare,
            String camp
    ) {
        if (valoare == null || valoare.isBlank()) {
            throw new IllegalArgumentException(
                    camp + " trebuie completat."
            );
        }

        return valoare.strip();
    }

    public void actualizeazaDate(
            String nume,
            String prenume,
            AdresaEmail email
    ) {
        String numeValidat = textObligatoriu(
                nume,
                "Numele"
        );

        String prenumeValidat = textObligatoriu(
                prenume,
                "Prenumele"
        );

        Objects.requireNonNull(
                email,
                "Adresa de email este obligatorie."
        );

        this.nume = numeValidat;
        this.prenume = prenumeValidat;
        this.email = email;
    }

    public void dezactiveaza() {
        activ = false;
    }

    @JsonProperty("idUtilizator")
    public Long getIdUtilizator() {
        return idUtilizator;
    }

    @JsonProperty("nume")
    public String getNume() {
        return nume;
    }

    @JsonProperty("prenume")
    public String getPrenume() {
        return prenume;
    }

    @JsonProperty("email")
    public AdresaEmail getEmail() {
        return email;
    }

    @JsonIgnore
    public String getHashParola() {
        return hashParola;
    }

    @JsonProperty("activ")
    public boolean isActiv() {
        return activ;
    }
}