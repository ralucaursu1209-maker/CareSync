package ro.caresync.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

@JsonRootName("serviciuMedical")
@JsonIgnoreProperties(ignoreUnknown = true)
public record ServiciuMedicalDTO(

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        Long idServiciuMedical,

        @NotBlank(message = "Denumirea serviciului este obligatorie")
        String denumire,

        @Positive(message = "Durata trebuie sa fie pozitiva")
        int durataMinute,

        @NotNull(message = "Tariful este obligatoriu")
        @PositiveOrZero(message = "Tariful nu poate fi negativ")
        BigDecimal tarif,

        @NotBlank(message = "Moneda este obligatorie")
        String moneda,

        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        boolean activ

) {
}