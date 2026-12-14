package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;

@Entity
@Table(name = "programe_lucru_medici")
@JsonRootName("programLucruMedic")
@JsonIgnoreProperties(ignoreUnknown = true)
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

    @NotNull
    @Embedded
    private IntervalOrar interval;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_medic",
            insertable = false,
            updatable = false,
            nullable = false
    )
    private Medic medic;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_cabinet",
            insertable = false,
            updatable = false,
            nullable = false
    )
    private Cabinet cabinet;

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

    public boolean contine(IntervalOrar intervalProgramare) {
        Objects.requireNonNull(
                intervalProgramare,
                "Intervalul programării este obligatoriu."
        );

        return !intervalProgramare.inceput()
                .isBefore(interval.inceput())
                && !intervalProgramare.sfarsit()
                .isAfter(interval.sfarsit());
    }

    @JsonProperty("idProgramLucru")
    public Long getIdProgramLucru() {
        return idProgramLucru;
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
}