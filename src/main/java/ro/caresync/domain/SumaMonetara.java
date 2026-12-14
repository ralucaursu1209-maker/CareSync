package ro.caresync.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

@Embeddable
public record SumaMonetara(

        @NotNull
        @PositiveOrZero
        @Column(name = "valoare", nullable = false)
        BigDecimal valoare,

        @NotNull
        @Column(name = "moneda", nullable = false, length = 3)
        Currency moneda

) {

    public SumaMonetara {
        Objects.requireNonNull(
                valoare,
                "Valoarea este obligatorie."
        );

        Objects.requireNonNull(
                moneda,
                "Moneda este obligatorie."
        );

        if (valoare.signum() < 0) {
            throw new IllegalArgumentException(
                    "Valoarea nu poate fi negativă."
            );
        }

        valoare = valoare.stripTrailingZeros();
    }
}