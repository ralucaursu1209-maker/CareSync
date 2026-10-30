package ro.caresync.domain;

import java.util.Objects;
import java.util.UUID;

public class ProgramLucruMedic {

    private final UUID id;
    private final UUID medicId;
    private UUID cabinetId;
    private IntervalOrar interval;

    public ProgramLucruMedic(
            UUID id,
            UUID medicId,
            UUID cabinetId,
            IntervalOrar interval
    ) {
        this.id = Objects.requireNonNull(id, "ID-ul este obligatoriu.");
        this.medicId = Objects.requireNonNull(
                medicId, "Medicul este obligatoriu."
        );
        actualizeaza(cabinetId, interval);
    }

    public void actualizeaza(UUID cabinetId, IntervalOrar interval) {
        Objects.requireNonNull(cabinetId, "Cabinetul este obligatoriu.");
        Objects.requireNonNull(interval, "Intervalul este obligatoriu.");

        this.cabinetId = cabinetId;
        this.interval = interval;
    }

    public boolean contine(IntervalOrar intervalProgramare) {
        Objects.requireNonNull(
                intervalProgramare, "Intervalul programării este obligatoriu."
        );

        return !intervalProgramare.inceput().isBefore(interval.inceput())
                && !intervalProgramare.sfarsit().isAfter(interval.sfarsit());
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
}
