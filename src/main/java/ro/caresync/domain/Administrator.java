package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;

@Entity
@Table(name = "administratori")
@PrimaryKeyJoinColumn(name = "id_utilizator")
@JsonRootName("administrator")
@JsonIgnoreProperties(ignoreUnknown = true)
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