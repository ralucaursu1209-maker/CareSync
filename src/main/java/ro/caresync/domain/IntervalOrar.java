package ro.caresync.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

@Embeddable
public record IntervalOrar(

        @NotNull
        @Column(name = "inceput", nullable = false)
        LocalDateTime inceput,

        @NotNull
        @Column(name = "sfarsit", nullable = false)
        LocalDateTime sfarsit

) {

    public IntervalOrar {
        Objects.requireNonNull(
                inceput,
                "Începutul intervalului este obligatoriu."
        );

        Objects.requireNonNull(
                sfarsit,
                "Sfârșitul intervalului este obligatoriu."
        );

        if (!sfarsit.isAfter(inceput)) {
            throw new IllegalArgumentException(
                    "Sfârșitul trebuie să fie după început."
            );
        }
    }

    public boolean seSuprapuneCu(IntervalOrar altInterval) {
        return inceput.isBefore(altInterval.sfarsit())
                && sfarsit.isAfter(altInterval.inceput());
    }
}