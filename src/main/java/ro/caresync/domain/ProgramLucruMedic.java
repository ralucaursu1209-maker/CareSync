package ro.caresync.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

@Entity
@Table(name = "programe_lucru_medici")
public class ProgramLucruMedic {

    @Id
    @Column(name = "id_program_lucru")
    private Long idProgramLucru;

    @NotNull
    @Column(name = "id_medic", nullable = false)
    private Long idMedic;

    @NotNull
    @Column(name = "id_cabinet", nullable = false)
    private Long idCabinet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_medic",
            insertable = false,
            updatable = false,
            nullable = false
    )
    private Medic medic;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_cabinet",
            insertable = false,
            updatable = false,
            nullable = false
    )
    private Cabinet cabinet;

    @NotNull
    @Embedded
    private IntervalOrar interval;

    protected ProgramLucruMedic() {
    }

    public ProgramLucruMedic(
            Long idProgramLucru,
            Long idMedic,
            Long idCabinet,
            IntervalOrar interval
    ) {
        this.idProgramLucru = Objects.requireNonNull(
                idProgramLucru,
                "ID-ul programului de lucru este obligatoriu."
        );

        this.idMedic = Objects.requireNonNull(
                idMedic,
                "Medicul este obligatoriu."
        );

        actualizeaza(idCabinet, interval);
    }

    public void actualizeaza(
            Long idCabinet,
            IntervalOrar interval
    ) {
        Objects.requireNonNull(
                idCabinet,
                "Cabinetul este obligatoriu."
        );

        Objects.requireNonNull(
                interval,
                "Intervalul este obligatoriu."
        );

        this.idCabinet = idCabinet;
        this.interval = interval;
    }

    public boolean contine(IntervalOrar intervalSolicitat) {
        Objects.requireNonNull(
                intervalSolicitat,
                "Intervalul solicitat este obligatoriu."
        );

        return !intervalSolicitat.inceput()
                .isBefore(interval.inceput())
                && !intervalSolicitat.sfarsit()
                .isAfter(interval.sfarsit());
    }

    public Long getIdProgramLucru() {
        return idProgramLucru;
    }

    public Long getIdMedic() {
        return idMedic;
    }

    public Long getIdCabinet() {
        return idCabinet;
    }

    public IntervalOrar getInterval() {
        return interval;
    }
}