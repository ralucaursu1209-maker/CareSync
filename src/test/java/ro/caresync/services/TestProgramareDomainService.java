package ro.caresync.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class TestProgramareDomainService {

    private IProgramareEntityRepository repository;
    private IProgramareDomainService service;
    private GeneratorId generatorId;

    private Long idPacient;
    private Long idMedic;
    private Long idCabinet;
    private ServiciuMedical serviciu;

    private final LocalDateTime acum =
            LocalDateTime.of(2030, 6, 10, 8, 0);

    @BeforeEach
    void pregateste() {
        generatorId = new GeneratorId();

        repository = new ProgramareEntityRepositoryImpl();

        IDisponibilitateRepository disponibilitate =
                new DisponibilitateRepositoryImpl();

        service = new ProgramareDomainServiceImpl(
                repository,
                disponibilitate,
                new ProgramareEntityFactoryImpl(generatorId)
        );

        idPacient = generatorId.urmatorulId();
        idMedic = generatorId.urmatorulId();
        idCabinet = generatorId.urmatorulId();

        serviciu = new ServiciuMedical(
                generatorId.urmatorulId(),
                "Consultație",
                30,
                new SumaMonetara(
                        new BigDecimal("200"),
                        Currency.getInstance("RON")
                )
        );

        disponibilitate.salveazaProgramLucru(
                new ProgramLucruMedic(
                        generatorId.urmatorulId(),
                        idMedic,
                        idCabinet,
                        new IntervalOrar(
                                acum.withHour(9),
                                acum.withHour(17)
                        )
                )
        );
    }

    @Test
    void creeazaProgramareValida() {
        Programare programare = service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );

        assertEquals(
                acum.withHour(10).plusMinutes(30),
                programare.getInterval().sfarsit()
        );

        assertEquals(
                serviciu.getTarif(),
                programare.getTarifRezervat()
        );

        assertTrue(
                repository.cautaDupaId(
                        programare.getIdProgramare()
                ).isPresent()
        );
    }

    @Test
    void respingeProgramareSuprapusa() {
        service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.creeazaProgramare(
                        generatorId.urmatorulId(),
                        idMedic,
                        idCabinet,
                        serviciu,
                        acum.withHour(10).plusMinutes(15),
                        acum
                )
        );

        assertEquals(1, repository.toate().size());
    }

    @Test
    void permiteProgramariConsecutive() {
        service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        assertDoesNotThrow(
                () -> service.creeazaProgramare(
                        idPacient,
                        idMedic,
                        idCabinet,
                        serviciu,
                        acum.withHour(10).plusMinutes(30),
                        acum
                )
        );

        assertEquals(2, repository.toate().size());
    }

    @Test
    void respingeProgramareInAfaraProgramului() {
        assertThrows(
                IllegalStateException.class,
                () -> service.creeazaProgramare(
                        idPacient,
                        idMedic,
                        idCabinet,
                        serviciu,
                        acum.withHour(18),
                        acum
                )
        );

        assertTrue(repository.toate().isEmpty());
    }

    @Test
    void anulareaElibereazaIntervalul() {
        Programare programare = service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        service.anuleazaProgramare(
                programare.getIdProgramare(),
                acum
        );

        assertEquals(
                StatusProgramare.ANULATA,
                programare.getStatus()
        );

        assertTrue(
                service.esteDisponibil(
                        idPacient,
                        idMedic,
                        idCabinet,
                        programare.getInterval()
                )
        );
    }

    @Test
    void reprogramareaActualizeazaIntervalul() {
        Programare programare = service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        IntervalOrar intervalInitial = programare.getInterval();

        // Se suprapune parțial cu propria rezervare.
        IntervalOrar intervalNou = new IntervalOrar(
                acum.withHour(10).plusMinutes(15),
                acum.withHour(10).plusMinutes(45)
        );

        service.reprogrameazaProgramare(
                programare.getIdProgramare(),
                intervalNou,
                acum
        );

        assertEquals(intervalNou, programare.getInterval());

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );

        // Partea eliberată a intervalului inițial este disponibilă.
        assertTrue(
                service.esteDisponibil(
                        idPacient,
                        idMedic,
                        idCabinet,
                        new IntervalOrar(
                                intervalInitial.inceput(),
                                intervalNou.inceput()
                        )
                )
        );
    }

    @Test
    void reprogramareaEsuataPastreazaIntervalulInitial() {
        Programare programare = service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        service.creeazaProgramare(
                generatorId.urmatorulId(),
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(11),
                acum
        );

        IntervalOrar intervalInitial = programare.getInterval();

        IntervalOrar intervalOcupat = new IntervalOrar(
                acum.withHour(11),
                acum.withHour(11).plusMinutes(30)
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.reprogrameazaProgramare(
                        programare.getIdProgramare(),
                        intervalOcupat,
                        acum
                )
        );

        assertEquals(intervalInitial, programare.getInterval());

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );
    }

    @Test
    void respingeAnulareaDupaIncepere() {
        Programare programare = service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.anuleazaProgramare(
                        programare.getIdProgramare(),
                        acum.withHour(10)
                )
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );
    }

    @Test
    void schimbareaServiciuluiActualizeazaDurataSiTariful() {
        Programare programare = service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        ServiciuMedical serviciuNou = new ServiciuMedical(
                generatorId.urmatorulId(),
                "Consultație extinsă",
                60,
                new SumaMonetara(
                        new BigDecimal("350"),
                        Currency.getInstance("RON")
                )
        );

        service.reprogrameazaProgramare(
                programare.getIdProgramare(),
                idMedic,
                idCabinet,
                serviciuNou,
                acum.withHour(11),
                acum
        );

        assertEquals(
                serviciuNou.getIdServiciuMedical(),
                programare.getIdServiciuMedical()
        );

        assertEquals(
                acum.withHour(11),
                programare.getInterval().inceput()
        );

        assertEquals(
                acum.withHour(12),
                programare.getInterval().sfarsit()
        );

        assertEquals(
                serviciuNou.getTarif(),
                programare.getTarifRezervat()
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );

        assertEquals(1, repository.toate().size());
    }

    @Test
    void acelasiServiciuPastreazaDurataSiTarifulRezervate() {
        Programare programare = service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        SumaMonetara tarifInitial = programare.getTarifRezervat();

        // Catalogul se modifică după rezervarea inițială.
        serviciu.actualizeaza(
                "Consultație",
                60,
                new SumaMonetara(
                        new BigDecimal("400"),
                        Currency.getInstance("RON")
                )
        );

        service.reprogrameazaProgramare(
                programare.getIdProgramare(),
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(11),
                acum
        );

        assertEquals(
                acum.withHour(11).plusMinutes(30),
                programare.getInterval().sfarsit()
        );

        assertEquals(
                tarifInitial,
                programare.getTarifRezervat()
        );
    }

    @Test
    void reprogramareaCompletaEsuataPastreazaToateDatele() {
        Programare programare = service.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        service.creeazaProgramare(
                generatorId.urmatorulId(),
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(11),
                acum
        );

        IntervalOrar intervalInitial = programare.getInterval();
        SumaMonetara tarifInitial = programare.getTarifRezervat();

        Long idServiciuInitial =
                programare.getIdServiciuMedical();

        ServiciuMedical serviciuNou = new ServiciuMedical(
                generatorId.urmatorulId(),
                "Consultație extinsă",
                60,
                new SumaMonetara(
                        new BigDecimal("350"),
                        Currency.getInstance("RON")
                )
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.reprogrameazaProgramare(
                        programare.getIdProgramare(),
                        idMedic,
                        idCabinet,
                        serviciuNou,
                        acum.withHour(11),
                        acum
                )
        );

        assertEquals(
                intervalInitial,
                programare.getInterval()
        );

        assertEquals(
                tarifInitial,
                programare.getTarifRezervat()
        );

        assertEquals(
                idServiciuInitial,
                programare.getIdServiciuMedical()
        );

        assertEquals(
                idMedic,
                programare.getIdMedic()
        );

        assertEquals(
                idCabinet,
                programare.getIdCabinet()
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );
    }

    @Test
    void reprogramareaSchimbaMediculSiCabinetul() {
        IProgramareEntityRepository rezervari =
                new ProgramareEntityRepositoryImpl();

        IDisponibilitateRepository disponibilitate =
                new DisponibilitateRepositoryImpl();

        IProgramareDomainService domeniu =
                new ProgramareDomainServiceImpl(
                        rezervari,
                        disponibilitate,
                        new ProgramareEntityFactoryImpl(generatorId)
                );

        Long idMedicNou = generatorId.urmatorulId();
        Long idCabinetNou = generatorId.urmatorulId();

        disponibilitate.salveazaProgramLucru(
                new ProgramLucruMedic(
                        generatorId.urmatorulId(),
                        idMedic,
                        idCabinet,
                        new IntervalOrar(
                                acum.withHour(9),
                                acum.withHour(17)
                        )
                )
        );

        disponibilitate.salveazaProgramLucru(
                new ProgramLucruMedic(
                        generatorId.urmatorulId(),
                        idMedicNou,
                        idCabinetNou,
                        new IntervalOrar(
                                acum.withHour(9),
                                acum.withHour(17)
                        )
                )
        );

        Programare programare = domeniu.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );

        Long idInitial = programare.getIdProgramare();

        IntervalOrar intervalInitial = programare.getInterval();

        domeniu.reprogrameazaProgramare(
                programare.getIdProgramare(),
                idMedicNou,
                idCabinetNou,
                serviciu,
                acum.withHour(11),
                acum
        );

        assertEquals(
                idInitial,
                programare.getIdProgramare()
        );

        assertEquals(
                idPacient,
                programare.getIdPacient()
        );

        assertEquals(
                idMedicNou,
                programare.getIdMedic()
        );

        assertEquals(
                idCabinetNou,
                programare.getIdCabinet()
        );

        assertEquals(
                acum.withHour(11),
                programare.getInterval().inceput()
        );

        assertTrue(
                domeniu.esteDisponibil(
                        idPacient,
                        idMedic,
                        idCabinet,
                        intervalInitial
                )
        );

        assertFalse(
                domeniu.esteDisponibil(
                        idPacient,
                        idMedicNou,
                        idCabinetNou,
                        programare.getInterval()
                )
        );

        assertTrue(
                rezervari.cautaDupaMedic(idMedic).isEmpty()
        );

        assertEquals(
                1,
                rezervari.cautaDupaMedic(idMedicNou).size()
        );

        assertEquals(1, rezervari.toate().size());
    }
}