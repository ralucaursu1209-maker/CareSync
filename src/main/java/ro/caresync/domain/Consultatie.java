package ro.caresync.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "consultatii")
public class Consultatie {

    @Id
    @Column(name = "id_consultatie")
    private Long idConsultatie;

    @NotNull
    @Column(name = "id_programare", nullable = false, unique = true)
    private Long idProgramare;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "id_programare",
            insertable = false,
            updatable = false,
            nullable = false,
            unique = true
    )
    private Programare programare;

    @NotNull
    @Column(name = "data_consultatiei", nullable = false)
    private LocalDateTime dataConsultatiei;

    @NotBlank
    @Column(
            name = "diagnostic",
            nullable = false,
            columnDefinition = "TEXT"
    )
    private String diagnostic;

    @NotBlank
    @Column(
            name = "tratament",
            nullable = false,
            columnDefinition = "TEXT"
    )
    private String tratament;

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
                "ID-ul programării este obligatoriu."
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

    public Long getIdConsultatie() {
        return idConsultatie;
    }

    public Long getIdProgramare() {
        return idProgramare;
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