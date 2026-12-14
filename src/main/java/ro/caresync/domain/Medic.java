package ro.caresync.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "medici")
@PrimaryKeyJoinColumn(name = "id_utilizator")
public class Medic extends Utilizator {

    @NotBlank
    @Column(name = "specializare", nullable = false)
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