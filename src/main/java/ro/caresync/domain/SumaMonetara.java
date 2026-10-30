package ro.caresync.domain;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record SumaMonetara(
        BigDecimal valoare,
        Currency moneda
) {

    public SumaMonetara {
        Objects.requireNonNull(valoare, "Valoarea este obligatorie.");
        Objects.requireNonNull(moneda, "Moneda este obligatorie.");

        if (valoare.signum() < 0) {
            throw new IllegalArgumentException(
                    "Valoarea nu poate fi negativă."
            );
        }

        valoare = valoare.stripTrailingZeros();
    }
}
