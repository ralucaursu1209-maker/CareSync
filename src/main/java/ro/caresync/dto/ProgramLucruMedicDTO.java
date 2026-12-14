package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import java.time.LocalDateTime;

@JsonRootName("programLucruMedic")
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProgramLucruMedicDTO(

        @JsonProperty("idProgramLucru")
        Long idProgramLucru,

        @JsonProperty("idMedic")
        Long idMedic,

        @JsonProperty("idCabinet")
        Long idCabinet,

        @JsonProperty("inceput")
        LocalDateTime inceput,

        @JsonProperty("sfarsit")
        LocalDateTime sfarsit

) {
}