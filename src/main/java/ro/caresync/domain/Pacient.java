package ro.caresync.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "pacienti")
@PrimaryKeyJoinColumn(name = "id_utilizator")
public class Pacient extends Utilizator {

    @NotBlank
    @Column(name = "telefon", nullable = false)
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