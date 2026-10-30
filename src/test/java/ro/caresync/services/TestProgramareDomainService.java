package ro.caresync.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TestProgramareDomainService {

    private IProgramareEntityRepository repository;
    private IProgramareDomainService service;

    private UUID pacientId;
    private UUID medicId;
    private UUID cabinetId;
    private ServiciuMedical serviciu;

    private final LocalDateTime acum =
            LocalDateTime.of(2030, 6, 10, 8, 0);

    @BeforeEach
    void pregateste() {
        repository = new ProgramareEntityRepositoryImpl();

        IDisponibilitateRepository disponibilitate =
                new DisponibilitateRepositoryImpl();

        service = new ProgramareDomainServiceImpl(
                repository,
                disponibilitate,
                new ProgramareEntityFactoryImpl()
        );

        pacientId = UUID.randomUUID();
        medicId = UUID.randomUUID();
        cabinetId = UUID.randomUUID();

        serviciu = new ServiciuMedical(
                UUID.randomUUID(),
                "Consultație",
                30,
                new SumaMonetara(
                        new BigDecimal("200"),
                        Currency.getInstance("RON")
                )
        );

        disponibilitate.salveazaProgramLucru(
                new ProgramLucruMedic(
                        UUID.randomUUID(),
                        medicId,
                        cabinetId,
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
                pacientId,
                medicId,
                cabinetId,
                serviciu,
                acum.withHour(10),
                acum
        );

        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
        assertEquals(
                acum.withHour(10).plusMinutes(30),
                programare.getInterval().sfarsit()
        );
        assertEquals(serviciu.getTarif(), programare.getTarifRezervat());
        assertTrue(repository.cautaDupaId(programare.getId()).isPresent());
    }

    @Test
    void respingeProgramareSuprapusa() {
        service.creeazaProgramare(
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.creeazaProgramare(
                        UUID.randomUUID(),
                        medicId,
                        cabinetId,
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
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
        );

        assertDoesNotThrow(
                () -> service.creeazaProgramare(
                        pacientId,
                        medicId,
                        cabinetId,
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
                        pacientId,
                        medicId,
                        cabinetId,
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
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
        );

        service.anuleazaProgramare(programare.getId(), acum);

        assertEquals(
                StatusProgramare.ANULATA,
                programare.getStatus()
        );

        assertTrue(service.esteDisponibil(
                pacientId, medicId, cabinetId,
                programare.getInterval()
        ));
    }

    @Test
    void reprogramareaActualizeazaIntervalul() {
        Programare programare = service.creeazaProgramare(
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
        );

        IntervalOrar intervalInitial = programare.getInterval();

        // Se suprapune parțial cu propria rezervare.
        IntervalOrar intervalNou = new IntervalOrar(
                acum.withHour(10).plusMinutes(15),
                acum.withHour(10).plusMinutes(45)
        );

        service.reprogrameazaProgramare(
                programare.getId(), intervalNou, acum
        );

        assertEquals(intervalNou, programare.getInterval());
        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());

        // Partea eliberată a intervalului inițial este disponibilă.
        assertTrue(service.esteDisponibil(
                pacientId, medicId, cabinetId,
                new IntervalOrar(
                        intervalInitial.inceput(),
                        intervalNou.inceput()
                )
        ));
    }

    @Test
    void reprogramareaEsuataPastreazaIntervalulInitial() {
        Programare programare = service.creeazaProgramare(
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
        );

        service.creeazaProgramare(
                UUID.randomUUID(), medicId, cabinetId,
                serviciu, acum.withHour(11), acum
        );

        IntervalOrar intervalInitial = programare.getInterval();

        IntervalOrar intervalOcupat = new IntervalOrar(
                acum.withHour(11),
                acum.withHour(11).plusMinutes(30)
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.reprogrameazaProgramare(
                        programare.getId(), intervalOcupat, acum
                )
        );

        assertEquals(intervalInitial, programare.getInterval());
        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
    }

    @Test
    void respingeAnulareaDupaIncepere() {
        Programare programare = service.creeazaProgramare(
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.anuleazaProgramare(
                        programare.getId(),
                        acum.withHour(10)
                )
        );

        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
    }
    @Test
    void schimbareaServiciuluiActualizeazaDurataSiTariful() {
        Programare programare = service.creeazaProgramare(
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
        );

        ServiciuMedical serviciuNou = new ServiciuMedical(
                UUID.randomUUID(),
                "Consultație extinsă",
                60,
                new SumaMonetara(
                        new BigDecimal("350"),
                        Currency.getInstance("RON")
                )
        );

        service.reprogrameazaProgramare(
                programare.getId(),
                medicId,
                cabinetId,
                serviciuNou,
                acum.withHour(11),
                acum
        );

        assertEquals(serviciuNou.getId(), programare.getServiciuMedicalId());
        assertEquals(acum.withHour(11), programare.getInterval().inceput());
        assertEquals(acum.withHour(12), programare.getInterval().sfarsit());
        assertEquals(serviciuNou.getTarif(), programare.getTarifRezervat());
        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
        assertEquals(1, repository.toate().size());
    }

    @Test
    void acelasiServiciuPastreazaDurataSiTarifulRezervate() {
        Programare programare = service.creeazaProgramare(
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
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
                programare.getId(),
                medicId,
                cabinetId,
                serviciu,
                acum.withHour(11),
                acum
        );

        assertEquals(
                acum.withHour(11).plusMinutes(30),
                programare.getInterval().sfarsit()
        );
        assertEquals(tarifInitial, programare.getTarifRezervat());
    }

    @Test
    void reprogramareaCompletaEsuataPastreazaToateDatele() {
        Programare programare = service.creeazaProgramare(
                pacientId, medicId, cabinetId,
                serviciu, acum.withHour(10), acum
        );

        service.creeazaProgramare(
                UUID.randomUUID(), medicId, cabinetId,
                serviciu, acum.withHour(11), acum
        );

        IntervalOrar intervalInitial = programare.getInterval();
        SumaMonetara tarifInitial = programare.getTarifRezervat();
        UUID serviciuInitialId = programare.getServiciuMedicalId();

        ServiciuMedical serviciuNou = new ServiciuMedical(
                UUID.randomUUID(),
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
                        programare.getId(),
                        medicId,
                        cabinetId,
                        serviciuNou,
                        acum.withHour(11),
                        acum
                )
        );

        assertEquals(intervalInitial, programare.getInterval());
        assertEquals(tarifInitial, programare.getTarifRezervat());
        assertEquals(serviciuInitialId, programare.getServiciuMedicalId());
        assertEquals(medicId, programare.getMedicId());
        assertEquals(cabinetId, programare.getCabinetId());
        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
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
                        new ProgramareEntityFactoryImpl()
                );

        UUID medicNouId = UUID.randomUUID();
        UUID cabinetNouId = UUID.randomUUID();

        disponibilitate.salveazaProgramLucru(
                new ProgramLucruMedic(
                        UUID.randomUUID(),
                        medicId,
                        cabinetId,
                        new IntervalOrar(
                                acum.withHour(9),
                                acum.withHour(17)
                        )
                )
        );

        disponibilitate.salveazaProgramLucru(
                new ProgramLucruMedic(
                        UUID.randomUUID(),
                        medicNouId,
                        cabinetNouId,
                        new IntervalOrar(
                                acum.withHour(9),
                                acum.withHour(17)
                        )
                )
        );

        Programare programare = domeniu.creeazaProgramare(
                pacientId,
                medicId,
                cabinetId,
                serviciu,
                acum.withHour(10),
                acum
        );

        UUID idInitial = programare.getId();
        IntervalOrar intervalInitial = programare.getInterval();

        domeniu.reprogrameazaProgramare(
                programare.getId(),
                medicNouId,
                cabinetNouId,
                serviciu,
                acum.withHour(11),
                acum
        );

        assertEquals(idInitial, programare.getId());
        assertEquals(pacientId, programare.getPacientId());
        assertEquals(medicNouId, programare.getMedicId());
        assertEquals(cabinetNouId, programare.getCabinetId());
        assertEquals(acum.withHour(11), programare.getInterval().inceput());

        assertTrue(domeniu.esteDisponibil(
                pacientId,
                medicId,
                cabinetId,
                intervalInitial
        ));

        assertFalse(domeniu.esteDisponibil(
                pacientId,
                medicNouId,
                cabinetNouId,
                programare.getInterval()
        ));

        assertTrue(rezervari.cautaDupaMedic(medicId).isEmpty());
        assertEquals(
                1, rezervari.cautaDupaMedic(medicNouId).size()
        );
        assertEquals(1, rezervari.toate().size());
    }
}

