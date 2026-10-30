package ro.caresync.domain;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Consultatie {

    private final UUID id;
    private final UUID programareId;
    private final LocalDateTime dataConsultatiei;
    private final String diagnostic;
    private final String tratament;

    public Consultatie(
            UUID id,
            UUID programareId,
            LocalDateTime dataConsultatiei,
            String diagnostic,
            String tratament
    ) {
        this.id = Objects.requireNonNull(
                id, "ID-ul este obligatoriu."
        );
        this.programareId = Objects.requireNonNull(
                programareId, "Programarea este obligatorie."
        );
        this.dataConsultatiei = Objects.requireNonNull(
                dataConsultatiei, "Data consultației este obligatorie."
        );
        this.diagnostic = textObligatoriu(diagnostic, "Diagnosticul");
        this.tratament = textObligatoriu(tratament, "Tratamentul");
    }

    private static String textObligatoriu(String valoare, String camp) {
        if (valoare == null || valoare.isBlank()) {
            throw new IllegalArgumentException(
                    camp + " trebuie completat."
            );
        }
        return valoare.strip();
    }

    public UUID getId() {
        return id;
    }

    public UUID getProgramareId() {
        return programareId;
    }

    public LocalDateTime getDataConsultatiei() {
        return dataConsultatiei;
    }

    public String getDiagnostic() {
        return diagnostic;
    }

    public String getTratament() {
        return tratament;
    }
}