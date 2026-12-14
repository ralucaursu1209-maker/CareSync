package ro.caresync.services;

import org.springframework.stereotype.Component;
import ro.caresync.domain.IntervalOrar;
import ro.caresync.domain.Programare;
import ro.caresync.domain.ServiciuMedical;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
public class ProgramareEntityFactoryImpl
        implements IProgramareEntityFactory {

    private final GeneratorId generatorId;

    public ProgramareEntityFactoryImpl(GeneratorId generatorId) {
        this.generatorId = generatorId;
    }

    @Override
    public Programare creeaza(
            Long idPacient,
            Long idMedic,
            Long idCabinet,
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
                generatorId.urmatorulId(),
                idPacient,
                idMedic,
                idCabinet,
                serviciu.getIdServiciuMedical(),
                interval,
                serviciu.getTarif(),
                acum
        );
    }
}