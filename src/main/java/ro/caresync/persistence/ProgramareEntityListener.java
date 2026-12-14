package ro.caresync.persistence;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.PreRemove;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ro.caresync.domain.Programare;

public class ProgramareEntityListener {

    private static final Logger logger =
            LoggerFactory.getLogger(ProgramareEntityListener.class);

    @PrePersist
    public void inainteDeInserare(Programare programare) {

        logger.info(
                "AUDIT - Inserare programare: ID={}, status={}",
                programare.getIdProgramare(),
                programare.getStatus()
        );
    }

    @PreUpdate
    public void inainteDeActualizare(Programare programare) {

        logger.info(
                "AUDIT - Actualizare programare: ID={}, status={}",
                programare.getIdProgramare(),
                programare.getStatus()
        );
    }

    @PreRemove
    public void inainteDeStergere(Programare programare) {

        logger.info(
                "AUDIT - Stergere programare: ID={}",
                programare.getIdProgramare()
        );
    }
}