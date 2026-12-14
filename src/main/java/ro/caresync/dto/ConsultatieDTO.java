package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

import java.time.LocalDateTime;

@JsonRootName("consultatie")
@JsonIgnoreProperties(ignoreUnknown = true)
public record ConsultatieDTO(

        @JsonProperty("idConsultatie")
        Long idConsultatie,

        @JsonProperty("idProgramare")
        Long idProgramare,

        @JsonProperty("dataConsultatiei")
        LocalDateTime dataConsultatiei,

        @JsonProperty("diagnostic")
        String diagnostic,

        @JsonProperty("tratament")
        String tratament

) {
}