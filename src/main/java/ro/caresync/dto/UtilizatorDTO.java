package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("utilizator")
@JsonIgnoreProperties(ignoreUnknown = true)
public record UtilizatorDTO(

        @JsonProperty("idUtilizator")
        Long idUtilizator,

        @JsonProperty("nume")
        String nume,

        @JsonProperty("prenume")
        String prenume,

        @JsonProperty("email")
        String email,

        @JsonProperty("activ")
        boolean activ,

        @JsonProperty("rol")
        String rol

) {
}