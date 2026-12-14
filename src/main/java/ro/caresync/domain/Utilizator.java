package ro.caresync.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

@Entity
@Table(name = "utilizatori")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Utilizator {

    @Id
    @Column(name = "id_utilizator")
    private Long idUtilizator;

    @NotBlank
    @Column(name = "nume", nullable = false)
    private String nume;

    @NotBlank
    @Column(name = "prenume", nullable = false)
    private String prenume;

    @NotNull
    @Embedded
    private AdresaEmail email;

    @NotBlank
    @Column(name = "hash_parola", nullable = false)
    private String hashParola;

    @Column(name = "activ", nullable = false)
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

    public Long getIdUtilizator() {
        return idUtilizator;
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

    public String getHashParola() {
        return hashParola;
    }

    public boolean isActiv() {
        return activ;
    }
}