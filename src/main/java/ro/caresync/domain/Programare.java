package ro.caresync.domain;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Programare {

    private final UUID id;
    private final UUID pacientId;
    private UUID medicId;
    private UUID cabinetId;
    private UUID serviciuMedicalId;
    private IntervalOrar interval;
    private SumaMonetara tarifRezervat;
    private StatusProgramare status;

    public Programare(
            UUID id,
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            UUID serviciuMedicalId,
            IntervalOrar interval,
            SumaMonetara tarifRezervat,
            LocalDateTime acum
    ) {
        this.id = Objects.requireNonNull(id, "ID-ul este obligatoriu.");
        this.pacientId = Objects.requireNonNull(
                pacientId, "Pacientul este obligatoriu."
        );
        this.medicId = Objects.requireNonNull(
                medicId, "Medicul este obligatoriu."
        );
        this.cabinetId = Objects.requireNonNull(
                cabinetId, "Cabinetul este obligatoriu."
        );
        this.serviciuMedicalId = Objects.requireNonNull(
                serviciuMedicalId, "Serviciul medical este obligatoriu."
        );
        this.tarifRezervat = Objects.requireNonNull(
                tarifRezervat, "Tariful rezervat este obligatoriu."
        );

        verificaIntervalViitor(interval, acum);
        this.interval = interval;
        this.status = StatusProgramare.ACTIVA;
    }

    public void anuleaza() {
        verificaActiva();
        status = StatusProgramare.ANULATA;
    }

    public void reprogrameaza(
            IntervalOrar intervalNou,
            LocalDateTime acum
    ) {
        verificaActiva();
        Objects.requireNonNull(acum, "Momentul curent este obligatoriu.");

        if (!interval.inceput().isAfter(acum)) {
            throw new IllegalStateException(
                    "Programarea a început și nu mai poate fi reprogramată."
            );
        }

        verificaIntervalViitor(intervalNou, acum);

        if (!java.time.Duration.between(
                interval.inceput(), interval.sfarsit()
        ).equals(java.time.Duration.between(
                intervalNou.inceput(), intervalNou.sfarsit()
        ))) {
            throw new IllegalArgumentException(
                    "Reprogramarea trebuie să păstreze durata rezervată."
            );
        }

        interval = intervalNou;
    }

    public void reprogrameaza(
            UUID medicNouId,
            UUID cabinetNouId,
            ServiciuMedical serviciuNou,
            LocalDateTime inceputNou,
            LocalDateTime acum
    ) {
        verificaActiva();

        Objects.requireNonNull(acum, "Momentul curent este obligatoriu.");

        if (!interval.inceput().isAfter(acum)) {
            throw new IllegalStateException(
                    "Programarea a început și nu mai poate fi reprogramată."
            );
        }

        Objects.requireNonNull(
                medicNouId, "Medicul este obligatoriu."
        );
        Objects.requireNonNull(
                cabinetNouId, "Cabinetul este obligatoriu."
        );
        Objects.requireNonNull(
                serviciuNou, "Serviciul medical este obligatoriu."
        );
        Objects.requireNonNull(
                inceputNou, "Începutul este obligatoriu."
        );

        if (!serviciuNou.isActiv()) {
            throw new IllegalStateException(
                    "Serviciul medical este inactiv."
            );
        }

        boolean schimbaServiciul =
                !serviciuMedicalId.equals(serviciuNou.getId());

        IntervalOrar intervalNou;
        SumaMonetara tarifNou;

        if (schimbaServiciul) {
            intervalNou = new IntervalOrar(
                    inceputNou,
                    inceputNou.plusMinutes(serviciuNou.getDurataMinute())
            );
            tarifNou = serviciuNou.getTarif();
        } else {
            java.time.Duration durataRezervata =
                    java.time.Duration.between(
                            interval.inceput(), interval.sfarsit()
                    );

            intervalNou = new IntervalOrar(
                    inceputNou,
                    inceputNou.plus(durataRezervata)
            );
            tarifNou = tarifRezervat;
        }

        verificaIntervalViitor(intervalNou, acum);

        this.medicId = medicNouId;
        this.cabinetId = cabinetNouId;
        this.serviciuMedicalId = serviciuNou.getId();
        this.interval = intervalNou;
        this.tarifRezervat = tarifNou;
    }

    public void finalizeaza() {
        verificaActiva();
        status = StatusProgramare.FINALIZATA;
    }

    private void verificaActiva() {
        if (status != StatusProgramare.ACTIVA) {
            throw new IllegalStateException(
                    "Operația necesită o programare activă."
            );
        }
    }

    private static void verificaIntervalViitor(
            IntervalOrar interval,
            LocalDateTime acum
    ) {
        Objects.requireNonNull(interval, "Intervalul este obligatoriu.");
        Objects.requireNonNull(acum, "Momentul curent este obligatoriu.");

        if (!interval.inceput().isAfter(acum)) {
            throw new IllegalArgumentException(
                    "Programarea trebuie să înceapă în viitor."
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getPacientId() {
        return pacientId;
    }

    public UUID getMedicId() {
        return medicId;
    }

    public UUID getCabinetId() {
        return cabinetId;
    }

    public UUID getServiciuMedicalId() {
        return serviciuMedicalId;
    }

    public IntervalOrar getInterval() {
        return interval;
    }

    public SumaMonetara getTarifRezervat() {
        return tarifRezervat;
    }

    public StatusProgramare getStatus() {
        return status;
    }
}