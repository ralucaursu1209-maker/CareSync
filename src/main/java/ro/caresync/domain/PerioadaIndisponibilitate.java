package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

@Entity
@Table(name = "perioade_indisponibilitate")
@JsonRootName("perioadaIndisponibilitate")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PerioadaIndisponibilitate {

    @Id
    @Column(name = "id_indisponibilitate")
    private Long idIndisponibilitate;

    @Column(name = "id_medic")
    private Long idMedic;

    @Column(name = "id_cabinet")
    private Long idCabinet;

    @NotNull
    @Embedded
    private IntervalOrar interval;

    @NotBlank
    @Column(nullable = false)
    private String motiv;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_medic",
            insertable = false,
            updatable = false
    )
    private Medic medic;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "id_cabinet",
            insertable = false,
            updatable = false
    )
    private Cabinet cabinet;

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
                    "Selectează fie un medic, fie un cabinet."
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
                    "Motivul este obligatoriu."
            );
        }

        this.interval = interval;
        this.motiv = motiv.strip();
    }

    @JsonProperty("idIndisponibilitate")
    public Long getIdIndisponibilitate() {
        return idIndisponibilitate;
    }

    @JsonProperty("idMedic")
    public Long getIdMedic() {
        return idMedic;
    }

    @JsonProperty("idCabinet")
    public Long getIdCabinet() {
        return idCabinet;
    }

    @JsonProperty("interval")
    public IntervalOrar getInterval() {
        return interval;
    }

    @JsonProperty("motiv")
    public String getMotiv() {
        return motiv;
    }
}