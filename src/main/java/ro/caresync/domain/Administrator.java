package ro.caresync.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "administratori")
@PrimaryKeyJoinColumn(name = "id_utilizator")
public class Administrator extends Utilizator {

    protected Administrator() {
    }

    public Administrator(
            Long idUtilizator,
            String nume,
            String prenume,
            AdresaEmail email,
            String hashParola
    ) {
        super(idUtilizator, nume, prenume, email, hashParola);
    }
}