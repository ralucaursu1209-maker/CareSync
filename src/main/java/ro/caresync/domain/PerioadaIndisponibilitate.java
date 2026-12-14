package ro.caresync.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

@Entity
@Table(name = "perioade_indisponibilitate")
public class PerioadaIndisponibilitate {

    @Id
    @Column(name = "id_indisponibilitate")
    private Long idIndisponibilitate;

    @Column(name = "id_medic")
    private Long idMedic;

    @Column(name = "id_cabinet")
    private Long idCabinet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_medic",
            insertable = false,
            updatable = false
    )
    private Medic medic;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_cabinet",
            insertable = false,
            updatable = false
    )
    private Cabinet cabinet;

    @NotNull
    @Embedded
    private IntervalOrar interval;

    @NotBlank
    @Column(name = "motiv", nullable = false)
    private String motiv;

    protected PerioadaIndisponibilitate() {
    }

    public PerioadaIndisponibilitate(
            Long idIndisponibilitate,
            Long idMedic,
            Long idCabinet,
            IntervalOrar interval,
            String motiv
    ) {
        this.idIndisponibilitate = Objects.requireNonNull(
                idIndisponibilitate,
                "ID-ul indisponibilității este obligatoriu."
        );

        if ((idMedic == null) == (idCabinet == null)) {
            throw new IllegalArgumentException(
                    "Indisponibilitatea trebuie să aparțină unui medic sau unui cabinet."
            );
        }

        this.idMedic = idMedic;
        this.idCabinet = idCabinet;

        actualizeaza(interval, motiv);
    }

    public void actualizeaza(
            IntervalOrar interval,
            String motiv
    ) {
        Objects.requireNonNull(
                interval,
                "Intervalul este obligatoriu."
        );

        if (motiv == null || motiv.isBlank()) {
            throw new IllegalArgumentException(
                    "Motivul indisponibilității este obligatoriu."
            );
        }

        this.interval = interval;
        this.motiv = motiv.strip();
    }

    public Long getIdIndisponibilitate() {
        return idIndisponibilitate;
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

    public String getMotiv() {
        return motiv;
    }
}