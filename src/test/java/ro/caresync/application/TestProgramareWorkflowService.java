package ro.caresync.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class TestProgramareWorkflowService {

    private IProgramareWorkflowService workflow;
    private IProgramareEntityRepository programari;
    private GeneratorId generatorId;

    private Pacient pacient;
    private Pacient altPacient;
    private Medic medic;
    private Administrator administrator;

    private Long idCabinet;
    private ServiciuMedical serviciu;
    private LocalDateTime inceput;

    private String tokenPacient;
    private String tokenAltPacient;
    private String tokenMedic;
    private String tokenAdministrator;

    @BeforeEach
    void pregateste() {
        generatorId = new GeneratorId();

        IUtilizatorEntityRepository utilizatori =
                new UtilizatorEntityRepositoryImpl();

        programari = new ProgramareEntityRepositoryImpl();

        IDisponibilitateRepository disponibilitate =
                new DisponibilitateRepositoryImpl();

        IProgramareDomainService domeniu =
                new ProgramareDomainServiceImpl(
                        programari,
                        disponibilitate,
                        new ProgramareEntityFactoryImpl(generatorId)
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
                generatorId.urmatorulId(),
                "Pop",
                "Ana",
                new AdresaEmail("ana@example.com"),
                hashParola,
                "0700000001"
        );

        altPacient = new Pacient(
                generatorId.urmatorulId(),
                "Stan",
                "Dan",
                new AdresaEmail("dan@example.com"),
                hashParola,
                "0700000002"
        );

        medic = new Medic(
                generatorId.urmatorulId(),
                "Ionescu",
                "Maria",
                new AdresaEmail("medic@example.com"),
                hashParola,
                "Cardiologie"
        );

        administrator = new Administrator(
                generatorId.urmatorulId(),
                "Dima",
                "Elena",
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

        cabinete.salveaza(
                new Cabinet(idCabinet, "Cabinet 1", "Etaj 1")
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
                        generatorId.urmatorulId(),
                        medic.getIdUtilizator(),
                        idCabinet,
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

        assertEquals(
                pacient.getIdUtilizator(),
                programare.getIdPacient()
        );

        assertEquals(1, programari.toate().size());
    }

    @Test
    void pacientulNuPoateCreaPentruAltPacient() {
        assertThrows(
                SecurityException.class,
                () -> workflow.creeazaProgramare(
                        tokenPacient,
                        altPacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        idCabinet,
                        serviciu.getIdServiciuMedical(),
                        inceput
                )
        );

        assertTrue(programari.toate().isEmpty());
    }

    @Test
    void administratorulPoateCreaPentruPacient() {
        Programare programare = workflow.creeazaProgramare(
                tokenAdministrator,
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                idCabinet,
                serviciu.getIdServiciuMedical(),
                inceput
        );

        assertEquals(
                pacient.getIdUtilizator(),
                programare.getIdPacient()
        );
    }

    @Test
    void mediculNuPoateCreaProgramari() {
        assertThrows(
                SecurityException.class,
                () -> workflow.creeazaProgramare(
                        tokenMedic,
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        idCabinet,
                        serviciu.getIdServiciuMedical(),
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
                        tokenAltPacient,
                        programare.getIdProgramare()
                )
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );
    }

    @Test
    void pacientulNuPoateReprogramaConsultatiaAltuia() {
        Programare programare = creeazaPentruPacient();
        IntervalOrar initial = programare.getInterval();

        assertThrows(
                SecurityException.class,
                () -> workflow.reprogrameazaProgramare(
                        tokenAltPacient,
                        programare.getIdProgramare(),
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
                1,
                workflow.vizualizeazaProgramari(tokenPacient).size()
        );

        assertTrue(
                workflow.vizualizeazaProgramari(tokenAltPacient)
                        .isEmpty()
        );

        assertEquals(
                1,
                workflow.vizualizeazaProgramari(tokenMedic).size()
        );

        assertEquals(
                1,
                workflow.vizualizeazaProgramari(tokenAdministrator)
                        .size()
        );

        assertEquals(
                programare.getIdProgramare(),
                workflow.vizualizeazaProgramari(tokenMedic)
                        .getFirst().getIdProgramare()
        );
    }

    @Test
    void respingeCabinetulInexistent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> workflow.creeazaProgramare(
                        tokenPacient,
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        generatorId.urmatorulId(),
                        serviciu.getIdServiciuMedical(),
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
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        idCabinet,
                        generatorId.urmatorulId(),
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
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        idCabinet,
                        serviciu.getIdServiciuMedical(),
                        inceput
                )
        );

        assertTrue(programari.toate().isEmpty());
    }

    @Test
    void listeazaMediciiCabineteleSiServiciileActive() {
        assertEquals(
                medic.getIdUtilizator(),
                workflow.mediciDisponibiliPentruSelectie(tokenPacient)
                        .getFirst().getIdUtilizator()
        );

        assertEquals(
                idCabinet,
                workflow.cabinetePentruSelectie(tokenPacient)
                        .getFirst().getIdCabinet()
        );

        assertEquals(
                serviciu.getIdServiciuMedical(),
                workflow.serviciiMedicaleActive(tokenPacient)
                        .getFirst().getIdServiciuMedical()
        );

        serviciu.dezactiveaza();

        assertTrue(
                workflow.serviciiMedicaleActive(tokenPacient)
                        .isEmpty()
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
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                idCabinet,
                serviciu.getIdServiciuMedical(),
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
                inceput,
                inceput.plusMinutes(30)
        );

        assertTrue(
                disponibile.stream().noneMatch(
                        interval -> interval.seSuprapuneCu(rezervat)
                )
        );
    }

    @Test
    void pacientulNuPoateCautaIntervalePentruAltPacient() {
        assertThrows(
                SecurityException.class,
                () -> workflow.intervaleDisponibile(
                        tokenAltPacient,
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        idCabinet,
                        serviciu.getIdServiciuMedical(),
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
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        idCabinet,
                        serviciu.getIdServiciuMedical(),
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
                programare.getIdProgramare(),
                medic.getIdUtilizator(),
                idCabinet,
                serviciu.getIdServiciuMedical(),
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

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );
    }

    @Test
    void altPacientNuPoateFolosiReprogramareaCompleta() {
        Programare programare = creeazaPentruPacient();
        IntervalOrar initial = programare.getInterval();

        assertThrows(
                SecurityException.class,
                () -> workflow.reprogrameazaProgramare(
                        tokenAltPacient,
                        programare.getIdProgramare(),
                        medic.getIdUtilizator(),
                        idCabinet,
                        serviciu.getIdServiciuMedical(),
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
                        programare.getIdProgramare(),
                        medic.getIdUtilizator(),
                        idCabinet,
                        serviciu.getIdServiciuMedical(),
                        inceput.plusHours(1)
                )
        );

        assertEquals(initial, programare.getInterval());
    }

    private Programare creeazaPentruPacient() {
        return workflow.creeazaProgramare(
                tokenPacient,
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                idCabinet,
                serviciu.getIdServiciuMedical(),
                inceput
        );
    }
}