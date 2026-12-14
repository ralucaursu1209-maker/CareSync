package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("pacient")
@JsonIgnoreProperties(ignoreUnknown = true)
public record PacientDTO(

        @JsonProperty("idUtilizator")
        Long idUtilizator,

        @JsonProperty("nume")
        String nume,

        @JsonProperty("prenume")
        String prenume,

        @JsonProperty("email")
        String email,

        @JsonProperty("telefon")
        String telefon,

        @JsonProperty("activ")
        boolean activ

) {
}