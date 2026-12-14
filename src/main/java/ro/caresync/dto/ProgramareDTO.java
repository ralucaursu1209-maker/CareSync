package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonRootName("programare")
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProgramareDTO(

        @JsonProperty("idProgramare")
        Long idProgramare,

        @JsonProperty("idPacient")
        Long idPacient,

        @JsonProperty("idMedic")
        Long idMedic,

        @JsonProperty("idCabinet")
        Long idCabinet,

        @JsonProperty("idServiciuMedical")
        Long idServiciuMedical,

        @JsonProperty("inceput")
        LocalDateTime inceput,

        @JsonProperty("sfarsit")
        LocalDateTime sfarsit,

        @JsonProperty("tarifRezervat")
        BigDecimal tarifRezervat,

        @JsonProperty("moneda")
        String moneda,

        @JsonProperty("status")
        String status

) {
}