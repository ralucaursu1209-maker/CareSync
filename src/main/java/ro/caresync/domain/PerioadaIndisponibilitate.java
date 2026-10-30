package ro.caresync.domain;

import java.util.Objects;
import java.util.UUID;

public class PerioadaIndisponibilitate {

    private final UUID id;
    private final UUID medicId;
    private final UUID cabinetId;
    private IntervalOrar interval;
    private String motiv;

    public PerioadaIndisponibilitate(
            UUID id,
            UUID medicId,
            UUID cabinetId,
            IntervalOrar interval,
            String motiv
    ) {
        this.id = Objects.requireNonNull(id, "ID-ul este obligatoriu.");

        if ((medicId == null) == (cabinetId == null)) {
            throw new IllegalArgumentException(
                    "Selectează fie un medic, fie un cabinet."
            );
        }

        this.medicId = medicId;
        this.cabinetId = cabinetId;
        actualizeaza(interval, motiv);
    }

    public void actualizeaza(IntervalOrar interval, String motiv) {
        Objects.requireNonNull(interval, "Intervalul este obligatoriu.");

        if (motiv == null || motiv.isBlank()) {
            throw new IllegalArgumentException(
                    "Motivul este obligatoriu."
            );
        }

        this.interval = interval;
        this.motiv = motiv.strip();
    }

    public UUID getId() {
        return id;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public UUID getCabinetId() {
        return cabinetId;
    }

    public IntervalOrar getInterval() {
        return interval;
    }

    public String getMotiv() {
        return motiv;
    }
}