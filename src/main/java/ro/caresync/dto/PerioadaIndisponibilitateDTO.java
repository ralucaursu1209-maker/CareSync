package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import java.time.LocalDateTime;

@JsonRootName("perioadaIndisponibilitate")
@JsonIgnoreProperties(ignoreUnknown = true)
public record PerioadaIndisponibilitateDTO(

        @JsonProperty("idIndisponibilitate")
        Long idIndisponibilitate,

        @JsonProperty("idMedic")
        Long idMedic,

        @JsonProperty("idCabinet")
        Long idCabinet,

        @JsonProperty("inceput")
        LocalDateTime inceput,

        @JsonProperty("sfarsit")
        LocalDateTime sfarsit,

        @JsonProperty("motiv")
        String motiv

) {
}