package ro.caresync.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TestProgramareWorkflowService {

    private IProgramareWorkflowService workflow;
    private IProgramareEntityRepository programari;

    private Pacient pacient;
    private Pacient altPacient;
    private Medic medic;
    private Administrator administrator;

    private UUID cabinetId;
    private ServiciuMedical serviciu;
    private LocalDateTime inceput;

    private String tokenPacient;
    private String tokenAltPacient;
    private String tokenMedic;
    private String tokenAdministrator;

    @BeforeEach
    void pregateste() {
        IUtilizatorEntityRepository utilizatori =
                new UtilizatorEntityRepositoryImpl();

        programari = new ProgramareEntityRepositoryImpl();

        IDisponibilitateRepository disponibilitate =
                new DisponibilitateRepositoryImpl();

        IProgramareDomainService domeniu =
                new ProgramareDomainServiceImpl(
                        programari,
                        disponibilitate,
                        new ProgramareEntityFactoryImpl()
                );

        ICabinetEntityRepository cabinete =
                new CabinetEntityRepositoryImpl();

        IServiciuMedicalEntityRepository servicii =
                new ServiciuMedicalEntityRepositoryImpl();

        IParolaService parole = new ParolaServiceImpl();

        IAutentificareService autentificare =
                new AutentificareServiceImpl(utilizatori, parole);

        workflow = new ProgramareWorkflowServiceImpl(
                utilizatori,
                programari,
                domeniu,
                cabinete,
                servicii,
                autentificare
        );

        // Același hash este reutilizat doar în datele acestui test.
        String hashParola = parole.genereazaHash("ParolaTest123!");

        pacient = new Pacient(
                UUID.randomUUID(), "Pop", "Ana",
                new AdresaEmail("ana@example.com"),
                hashParola, "0700000001"
        );

        altPacient = new Pacient(
                UUID.randomUUID(), "Stan", "Dan",
                new AdresaEmail("dan@example.com"),
                hashParola, "0700000002"
        );

        medic = new Medic(
                UUID.randomUUID(), "Ionescu", "Maria",
                new AdresaEmail("medic@example.com"),
                hashParola, "Cardiologie"
        );

        administrator = new Administrator(
                UUID.randomUUID(), "Dima", "Elena",
                new AdresaEmail("admin@example.com"),
                hashParola
        );

        utilizatori.salveaza(pacient);
        utilizatori.salveaza(altPacient);
        utilizatori.salveaza(medic);
        utilizatori.salveaza(administrator);

        tokenPacient = autentificare.autentifica(
                pacient.getEmail(), "ParolaTest123!"
        );

        tokenAltPacient = autentificare.autentifica(
                altPacient.getEmail(), "ParolaTest123!"
        );

        tokenMedic = autentificare.autentifica(
                medic.getEmail(), "ParolaTest123!"
        );

        tokenAdministrator = autentificare.autentifica(
                administrator.getEmail(), "ParolaTest123!"
        );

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

        cabinete.salveaza(
                new Cabinet(cabinetId, "Cabinet 1", "Etaj 1")
        );
        servicii.salveaza(serviciu);

        inceput = LocalDateTime.now()
                .plusDays(2)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        disponibilitate.salveazaProgramLucru(
                new ProgramLucruMedic(
                        UUID.randomUUID(),
                        medic.getId(),
                        cabinetId,
                        new IntervalOrar(
                                inceput.withHour(9),
                                inceput.withHour(17)
                        )
                )
        );
    }

    @Test
    void pacientulPoateFolosiReprogramareaCompleta() {
        Programare programare = creeazaPentruPacient();

        assertEquals(pacient.getId(), programare.getPacientId());
        assertEquals(1, programari.toate().size());
    }

    @Test
    void pacientulNuPoateCreaPentruAltPacient() {
        assertThrows(
                SecurityException.class,
                () -> workflow.creeazaProgramare(
                        tokenPacient,
                        altPacient.getId(),
                        medic.getId(),
                        cabinetId,
                        serviciu.getId(),
                        inceput
                )
        );

        assertTrue(programari.toate().isEmpty());
    }

    @Test
    void administratorulPoateCreaPentruPacient() {
        Programare programare = workflow.creeazaProgramare(
                tokenAdministrator,
                pacient.getId(),
                medic.getId(),
                cabinetId,
                serviciu.getId(),
                inceput
        );

        assertEquals(pacient.getId(), programare.getPacientId());
    }

    @Test
    void mediculNuPoateCreaProgramari() {
        assertThrows(
                SecurityException.class,
                () -> workflow.creeazaProgramare(
                        tokenMedic,
                        pacient.getId(),
                        medic.getId(),
                        cabinetId,
                        serviciu.getId(),
                        inceput
                )
        );

        assertTrue(programari.toate().isEmpty());
    }

    @Test
    void pacientulNuPoateAnulaProgramareaAltuia() {
        Programare programare = creeazaPentruPacient();

        assertThrows(
                SecurityException.class,
                () -> workflow.anuleazaProgramare(
                        tokenAltPacient, programare.getId()
                )
        );

        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
    }

    @Test
    void pacientulNuPoateReprogramaConsultatiaAltuia() {
        Programare programare = creeazaPentruPacient();
        IntervalOrar initial = programare.getInterval();

        assertThrows(
                SecurityException.class,
                () -> workflow.reprogrameazaProgramare(
                        tokenAltPacient,
                        programare.getId(),
                        new IntervalOrar(
                                inceput.plusHours(1),
                                inceput.plusHours(1).plusMinutes(30)
                        )
                )
        );

        assertEquals(initial, programare.getInterval());
    }

    @Test
    void contulDezactivatNuPoateAccesaProgramarile() {
        pacient.dezactiveaza();

        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaProgramari(tokenPacient)
        );
    }

    @Test
    void vizualizareaRespectaRolul() {
        Programare programare = creeazaPentruPacient();

        assertEquals(
                1, workflow.vizualizeazaProgramari(tokenPacient).size()
        );

        assertTrue(
                workflow.vizualizeazaProgramari(tokenAltPacient).isEmpty()
        );

        assertEquals(
                1, workflow.vizualizeazaProgramari(tokenMedic).size()
        );

        assertEquals(
                1,
                workflow.vizualizeazaProgramari(tokenAdministrator).size()
        );

        assertEquals(
                programare.getId(),
                workflow.vizualizeazaProgramari(tokenMedic)
                        .getFirst().getId()
        );
    }

    @Test
    void respingeCabinetulInexistent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workflow.creeazaProgramare(
                        tokenPacient,
                        pacient.getId(),
                        medic.getId(),
                        UUID.randomUUID(),
                        serviciu.getId(),
                        inceput
                )
        );

        assertTrue(programari.toate().isEmpty());
    }

    @Test
    void respingeServiciulInexistent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workflow.creeazaProgramare(
                        tokenPacient,
                        pacient.getId(),
                        medic.getId(),
                        cabinetId,
                        UUID.randomUUID(),
                        inceput
                )
        );

        assertTrue(programari.toate().isEmpty());
    }

    @Test
    void respingeServiciulDezactivat() {
        serviciu.dezactiveaza();

        assertThrows(
                IllegalStateException.class,
                () -> workflow.creeazaProgramare(
                        tokenPacient,
                        pacient.getId(),
                        medic.getId(),
                        cabinetId,
                        serviciu.getId(),
                        inceput
                )
        );

        assertTrue(programari.toate().isEmpty());
    }

    private Programare creeazaPentruPacient() {
        return workflow.creeazaProgramare(
                tokenPacient,
                pacient.getId(),
                medic.getId(),
                cabinetId,
                serviciu.getId(),
                inceput
        );
    }
    @Test
    void listeazaMediciiCabineteleSiServiciileActive() {
        assertEquals(
                medic.getId(),
                workflow.mediciDisponibiliPentruSelectie(tokenPacient)
                        .getFirst().getId()
        );

        assertEquals(
                cabinetId,
                workflow.cabinetePentruSelectie(tokenPacient)
                        .getFirst().getId()
        );

        assertEquals(
                serviciu.getId(),
                workflow.serviciiMedicaleActive(tokenPacient)
                        .getFirst().getId()
        );

        serviciu.dezactiveaza();

        assertTrue(
                workflow.serviciiMedicaleActive(tokenPacient).isEmpty()
        );
    }

    @Test
    void cautareaExcludeIntervaleleCareSeSuprapunCuRezervarea() {
        creeazaPentruPacient();

        IntervalOrar perioada = new IntervalOrar(
                inceput.minusHours(1),
                inceput.plusHours(1)
        );

        var disponibile = workflow.intervaleDisponibile(
                tokenPacient,
                pacient.getId(),
                medic.getId(),
                cabinetId,
                serviciu.getId(),
                perioada
        );

        // Căutare 09–11, serviciu de 30 minute.
        // Rezervarea existentă este 10–10:30.
        assertEquals(4, disponibile.size());

        assertEquals(
                inceput.minusHours(1),
                disponibile.getFirst().inceput()
        );

        assertEquals(
                inceput.plusMinutes(30),
                disponibile.getLast().inceput()
        );

        IntervalOrar rezervat = new IntervalOrar(
                inceput, inceput.plusMinutes(30)
        );

        assertTrue(disponibile.stream().noneMatch(
                interval -> interval.seSuprapuneCu(rezervat)
        ));
    }

    @Test
    void pacientulNuPoateCautaIntervalePentruAltPacient() {
        assertThrows(
                SecurityException.class,
                () -> workflow.intervaleDisponibile(
                        tokenAltPacient,
                        pacient.getId(),
                        medic.getId(),
                        cabinetId,
                        serviciu.getId(),
                        new IntervalOrar(
                                inceput,
                                inceput.plusHours(1)
                        )
                )
        );
    }

    @Test
    void respingeCautareaMaiLungaDe31DeZile() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workflow.intervaleDisponibile(
                        tokenPacient,
                        pacient.getId(),
                        medic.getId(),
                        cabinetId,
                        serviciu.getId(),
                        new IntervalOrar(
                                inceput,
                                inceput.plusDays(32)
                        )
                )
        );
    }

    @Test
    void selectiaNecesitaSesiuneValida() {
        assertThrows(
                SecurityException.class,
                () -> workflow.mediciDisponibiliPentruSelectie(
                        "token-inexistent"
                )
        );

        assertThrows(
                SecurityException.class,
                () -> workflow.cabinetePentruSelectie(
                        "token-inexistent"
                )
        );

        assertThrows(
                SecurityException.class,
                () -> workflow.serviciiMedicaleActive(
                        "token-inexistent"
                )
        );
    }
    @Test
    void pacientulPoateReprogramaCuAltServiciu() {
        Programare programare = creeazaPentruPacient();

        workflow.reprogrameazaProgramare(
                tokenPacient,
                programare.getId(),
                medic.getId(),
                cabinetId,
                serviciu.getId(),
                inceput.plusHours(1)
        );

        assertEquals(
                inceput.plusHours(1),
                programare.getInterval().inceput()
        );
        assertEquals(
                inceput.plusHours(1).plusMinutes(30),
                programare.getInterval().sfarsit()
        );
        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
    }

    @Test
    void altPacientNuPoateFolosiReprogramareaCompleta() {
        Programare programare = creeazaPentruPacient();
        IntervalOrar initial = programare.getInterval();

        assertThrows(
                SecurityException.class,
                () -> workflow.reprogrameazaProgramare(
                        tokenAltPacient,
                        programare.getId(),
                        medic.getId(),
                        cabinetId,
                        serviciu.getId(),
                        inceput.plusHours(1)
                )
        );

        assertEquals(initial, programare.getInterval());
    }

    @Test
    void reprogramareaCompletaRespingeTokenulInvalid() {
        Programare programare = creeazaPentruPacient();
        IntervalOrar initial = programare.getInterval();

        assertThrows(
                SecurityException.class,
                () -> workflow.reprogrameazaProgramare(
                        "token-inexistent",
                        programare.getId(),
                        medic.getId(),
                        cabinetId,
                        serviciu.getId(),
                        inceput.plusHours(1)
                )
        );

        assertEquals(initial, programare.getInterval());
    }
}