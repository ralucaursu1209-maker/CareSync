package ro.caresync.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public record IntervalOrar(
        LocalDateTime inceput,
        LocalDateTime sfarsit
) {

    public IntervalOrar {
        Objects.requireNonNull(inceput, "Începutul este obligatoriu.");
        Objects.requireNonNull(sfarsit, "Sfârșitul este obligatoriu.");

        if (!sfarsit.isAfter(inceput)) {
            throw new IllegalArgumentException(
                    "Sfârșitul trebuie să fie ulterior începutului."
            );
        }
    }

    public boolean seSuprapuneCu(IntervalOrar altInterval) {
        Objects.requireNonNull(altInterval, "Intervalul este obligatoriu.");

        return inceput.isBefore(altInterval.sfarsit())
                && altInterval.inceput().isBefore(sfarsit);
    }
}