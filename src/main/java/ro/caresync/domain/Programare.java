package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import ro.caresync.persistence.ProgramareEntityListener;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "programari")
@EntityListeners(ProgramareEntityListener.class)
@JsonRootName("programare")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Programare {

    @Id
    @Column(name = "id_programare")
    private Long idProgramare;

    @NotNull
    @Column(name = "id_pacient", nullable = false)
    private Long idPacient;

    @NotNull
    @Column(name = "id_medic", nullable = false)
    private Long idMedic;

    @NotNull
    @Column(name = "id_cabinet", nullable = false)
    private Long idCabinet;

    @NotNull
    @Column(name = "id_serviciu_medical", nullable = false)
    private Long idServiciuMedical;

    @NotNull
    @Embedded
    private IntervalOrar interval;

    @NotNull
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(
                    name = "valoare",
                    column = @Column(
                            name = "tarif_rezervat",
                            nullable = false
                    )
            ),
            @AttributeOverride(
                    name = "moneda",
                    column = @Column(
                            name = "moneda_tarif",
                            nullable = false,
                            length = 3
                    )
            )
    })
    private SumaMonetara tarifRezervat;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusProgramare status;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_pacient",
            insertable = false,
            updatable = false,
            nullable = false
    )
    private Pacient pacient;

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

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_serviciu_medical",
            insertable = false,
            updatable = false,
            nullable = false
    )
    private ServiciuMedical serviciuMedical;

    protected Programare() {
    }

    public Programare(
            Long idProgramare,
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            Long idServiciuMedical,
            IntervalOrar interval,
            SumaMonetara tarifRezervat,
            LocalDateTime acum
    ) {
        this.idProgramare = Objects.requireNonNull(
                idProgramare,
                "ID-ul programării este obligatoriu."
        );

        this.idPacient = Objects.requireNonNull(
                idPacient,
                "Pacientul este obligatoriu."
        );

        this.idMedic = Objects.requireNonNull(
                idMedic,
                "Medicul este obligatoriu."
        );

        this.idCabinet = Objects.requireNonNull(
                idCabinet,
                "Cabinetul este obligatoriu."
        );

        this.idServiciuMedical = Objects.requireNonNull(
                idServiciuMedical,
                "Serviciul medical este obligatoriu."
        );

        this.tarifRezervat = Objects.requireNonNull(
                tarifRezervat,
                "Tariful rezervat este obligatoriu."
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

        Objects.requireNonNull(
                acum,
                "Momentul curent este obligatoriu."
        );

        if (!interval.inceput().isAfter(acum)) {
            throw new IllegalStateException(
                    "Programarea a început și nu mai poate fi reprogramată."
            );
        }

        verificaIntervalViitor(intervalNou, acum);

        Duration durataRezervata = Duration.between(
                interval.inceput(),
                interval.sfarsit()
        );

        Duration durataNoua = Duration.between(
                intervalNou.inceput(),
                intervalNou.sfarsit()
        );

        if (!durataRezervata.equals(durataNoua)) {
            throw new IllegalArgumentException(
                    "Reprogramarea trebuie să păstreze durata rezervată."
            );
        }

        this.interval = intervalNou;
    }

    public void reprogrameaza(
            Long idMedicNou,
            Long idCabinetNou,
            ServiciuMedical serviciuNou,
            LocalDateTime inceputNou,
            LocalDateTime acum
    ) {
        verificaActiva();

        Objects.requireNonNull(
                acum,
                "Momentul curent este obligatoriu."
        );

        if (!interval.inceput().isAfter(acum)) {
            throw new IllegalStateException(
                    "Programarea a început și nu mai poate fi reprogramată."
            );
        }

        Objects.requireNonNull(
                idMedicNou,
                "Medicul este obligatoriu."
        );

        Objects.requireNonNull(
                idCabinetNou,
                "Cabinetul este obligatoriu."
        );

        Objects.requireNonNull(
                serviciuNou,
                "Serviciul medical este obligatoriu."
        );

        Objects.requireNonNull(
                inceputNou,
                "Începutul este obligatoriu."
        );

        if (!serviciuNou.isActiv()) {
            throw new IllegalStateException(
                    "Serviciul medical este inactiv."
            );
        }

        boolean schimbaServiciul =
                !idServiciuMedical.equals(
                        serviciuNou.getIdServiciuMedical()
                );

        IntervalOrar intervalNou;
        SumaMonetara tarifNou;

        if (schimbaServiciul) {
            intervalNou = new IntervalOrar(
                    inceputNou,
                    inceputNou.plusMinutes(
                            serviciuNou.getDurataMinute()
                    )
            );

            tarifNou = serviciuNou.getTarif();
        } else {
            Duration durataRezervata = Duration.between(
                    interval.inceput(),
                    interval.sfarsit()
            );

            intervalNou = new IntervalOrar(
                    inceputNou,
                    inceputNou.plus(durataRezervata)
            );

            tarifNou = tarifRezervat;
        }

        verificaIntervalViitor(intervalNou, acum);

        this.idMedic = idMedicNou;
        this.idCabinet = idCabinetNou;
        this.idServiciuMedical =
                serviciuNou.getIdServiciuMedical();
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
        Objects.requireNonNull(
                interval,
                "Intervalul este obligatoriu."
        );

        Objects.requireNonNull(
                acum,
                "Momentul curent este obligatoriu."
        );

        if (!interval.inceput().isAfter(acum)) {
            throw new IllegalArgumentException(
                    "Programarea trebuie să înceapă în viitor."
            );
        }
    }

    @JsonProperty("idProgramare")
    public Long getIdProgramare() {
        return idProgramare;
    }

    @JsonProperty("idPacient")
    public Long getIdPacient() {
        return idPacient;
    }

    @JsonProperty("idMedic")
    public Long getIdMedic() {
        return idMedic;
    }

    @JsonProperty("idCabinet")
    public Long getIdCabinet() {
        return idCabinet;
    }

    @JsonProperty("idServiciuMedical")
    public Long getIdServiciuMedical() {
        return idServiciuMedical;
    }

    @JsonProperty("interval")
    public IntervalOrar getInterval() {
        return interval;
    }

    @JsonProperty("tarifRezervat")
    public SumaMonetara getTarifRezervat() {
        return tarifRezervat;
    }

    @JsonProperty("status")
    public StatusProgramare getStatus() {
        return status;
    }
}