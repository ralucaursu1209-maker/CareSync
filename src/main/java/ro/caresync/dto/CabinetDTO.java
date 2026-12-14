package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.validation.constraints.NotBlank;

@JsonRootName("cabinet")
@JsonIgnoreProperties(ignoreUnknown = true)
public record CabinetDTO(

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        Long idCabinet,

        @NotBlank(message = "Denumirea cabinetului este obligatorie")
        @JsonProperty("denumire")
        String denumire,

        @NotBlank(message = "Locatia cabinetului este obligatorie")
        @JsonProperty("locatie")
        String locatie

) {
}