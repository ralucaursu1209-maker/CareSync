package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("medic")
@JsonIgnoreProperties(ignoreUnknown = true)
public record MedicDTO(

        @JsonProperty("idUtilizator")
        Long idUtilizator,

        @JsonProperty("nume")
        String nume,

        @JsonProperty("prenume")
        String prenume,

        @JsonProperty("email")
        String email,

        @JsonProperty("specializare")
        String specializare,

        @JsonProperty("activ")
        boolean activ

) {
}