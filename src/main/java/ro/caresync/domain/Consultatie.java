package ro.caresync.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "consultatii")
@JsonRootName("consultatie")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Consultatie {

    @Id
    @Column(name = "id_consultatie")
    private Long idConsultatie;

    @NotNull
    @Column(name = "id_programare", nullable = false, unique = true)
    private Long idProgramare;

    @NotNull
    @Column(name = "data_consultatiei", nullable = false)
    private LocalDateTime dataConsultatiei;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String diagnostic;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String tratament;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_programare",
            insertable = false,
            updatable = false,
            nullable = false,
            unique = true
    )
    private Programare programare;

    protected Consultatie() {
    }

    public Consultatie(
            Long idConsultatie,
            Long idProgramare,
            LocalDateTime dataConsultatiei,
            String diagnostic,
            String tratament
    ) {
        this.idConsultatie = Objects.requireNonNull(
                idConsultatie,
                "ID-ul consultației este obligatoriu."
        );

        this.idProgramare = Objects.requireNonNull(
                idProgramare,
                "Programarea este obligatorie."
        );

        this.dataConsultatiei = Objects.requireNonNull(
                dataConsultatiei,
                "Data consultației este obligatorie."
        );

        this.diagnostic = textObligatoriu(
                diagnostic,
                "Diagnosticul"
        );

        this.tratament = textObligatoriu(
                tratament,
                "Tratamentul"
        );
    }

    private static String textObligatoriu(
            String valoare,
            String camp
    ) {
        if (valoare == null || valoare.isBlank()) {
            throw new IllegalArgumentException(
                    camp + " trebuie completat."
            );
        }

        return valoare.strip();
    }

    @JsonProperty("idConsultatie")
    public Long getIdConsultatie() {
        return idConsultatie;
    }

    @JsonProperty("idProgramare")
    public Long getIdProgramare() {
        return idProgramare;
    }

    @JsonProperty("dataConsultatiei")
    public LocalDateTime getDataConsultatiei() {
        return dataConsultatiei;
    }

    @JsonProperty("diagnostic")
    public String getDiagnostic() {
        return diagnostic;
    }

    @JsonProperty("tratament")
    public String getTratament() {
        return tratament;
    }
}