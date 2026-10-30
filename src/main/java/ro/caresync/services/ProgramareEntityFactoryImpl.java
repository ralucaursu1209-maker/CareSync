package ro.caresync.services;

import org.springframework.stereotype.Component;
import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Component
public class ProgramareEntityFactoryImpl
        implements IProgramareEntityFactory {

    @Override
    public Programare creeaza(
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            ServiciuMedical serviciu,
            LocalDateTime inceput,
            LocalDateTime acum
    ) {
        Objects.requireNonNull(
                serviciu, "Serviciul medical este obligatoriu."
        );
        Objects.requireNonNull(
                inceput, "Începutul este obligatoriu."
        );

        if (!serviciu.isActiv()) {
            throw new IllegalStateException(
                    "Serviciul medical este inactiv."
            );
        }

        LocalDateTime sfarsit =
                inceput.plusMinutes(serviciu.getDurataMinute());

        IntervalOrar interval = new IntervalOrar(inceput, sfarsit);

        return new Programare(
                UUID.randomUUID(),
                pacientId,
                medicId,
                cabinetId,
                serviciu.getId(),
                interval,
                serviciu.getTarif(),
                acum
        );
    }
}