package ro.caresync.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class TestConsultatieWorkflowService {

    private IConsultatieWorkflowService workflow;
    private IConsultatieEntityRepository consultatii;
    private GeneratorId generatorId;

    private Pacient pacient;
    private Pacient altPacient;
    private Medic medic;
    private Medic altMedic;
    private Administrator administrator;
    private Programare programare;
    private Consultatie consultatieAnterioara;

    private String tokenPacient;
    private String tokenAltPacient;
    private String tokenMedic;
    private String tokenAltMedic;
    private String tokenAdministrator;

    @BeforeEach
    void pregateste() {
        generatorId = new GeneratorId();

        IUtilizatorEntityRepository utilizatori =
                new UtilizatorEntityRepositoryImpl();

        IProgramareEntityRepository programari =
                new ProgramareEntityRepositoryImpl();

        IDisponibilitateRepository disponibilitate =
                new DisponibilitateRepositoryImpl();

        consultatii = new ConsultatieEntityRepositoryImpl();

        IProgramareDomainService programareService =
                new ProgramareDomainServiceImpl(
                        programari,
                        disponibilitate,
                        new ProgramareEntityFactoryImpl(generatorId)
                );

        IConsultatieDomainService consultatieService =
                new ConsultatieDomainServiceImpl(
                        consultatii,
                        programari,
                        programareService,
                        generatorId
                );

        IParolaService parole = new ParolaServiceImpl();

        IAutentificareService autentificare =
                new AutentificareServiceImpl(utilizatori, parole);

        workflow = new ConsultatieWorkflowServiceImpl(
                utilizatori,
                programari,
                consultatieService,
                autentificare
        );

        // Reutilizat doar pentru pregătirea datelor de test.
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

        altMedic = new Medic(
                generatorId.urmatorulId(),
                "Dima",
                "Ion",
                new AdresaEmail("altmedic@example.com"),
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
        utilizatori.salveaza(altMedic);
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

        tokenAltMedic = autentificare.autentifica(
                altMedic.getEmail(), "ParolaTest123!"
        );

        tokenAdministrator = autentificare.autentifica(
                administrator.getEmail(), "ParolaTest123!"
        );

        Long idCabinet = generatorId.urmatorulId();

        SumaMonetara tarif = new SumaMonetara(
                new BigDecimal("200"),
                Currency.getInstance("RON")
        );

        LocalDateTime inceput = LocalDateTime.now()
                .minusDays(1)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        Programare anterioara = new Programare(
                generatorId.urmatorulId(),
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                idCabinet,
                generatorId.urmatorulId(),
                new IntervalOrar(
                        inceput.minusDays(2),
                        inceput.minusDays(2).plusMinutes(30)
                ),
                tarif,
                inceput.minusDays(3)
        );

        programari.salveaza(anterioara);

        consultatieAnterioara =
                consultatieService.inregistreazaConsultatie(
                        anterioara.getIdProgramare(),
                        medic.getIdUtilizator(),
                        inceput.minusDays(2).plusMinutes(30),
                        "Diagnostic anterior",
                        "Nu se recomandă tratament"
                );

        programare = new Programare(
                generatorId.urmatorulId(),
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                idCabinet,
                generatorId.urmatorulId(),
                new IntervalOrar(
                        inceput,
                        inceput.plusMinutes(30)
                ),
                tarif,
                inceput.minusDays(1)
        );

        programari.salveaza(programare);
    }

    @Test
    void pacientulVedeIstoriculPropriu() {
        assertEquals(
                consultatieAnterioara.getIdConsultatie(),
                workflow.vizualizeazaIstoric(
                        tokenPacient,
                        pacient.getIdUtilizator()
                ).getFirst().getIdConsultatie()
        );
    }

    @Test
    void pacientulNuVedeIstoriculAltuia() {
        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenAltPacient,
                        pacient.getIdUtilizator()
                )
        );
    }

    @Test
    void mediculCuProgramareActivaVedeIstoricul() {
        assertEquals(
                1,
                workflow.vizualizeazaIstoric(
                        tokenMedic,
                        pacient.getIdUtilizator()
                ).size()
        );
    }

    @Test
    void mediculFaraProgramareNuVedeIstoricul() {
        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenAltMedic,
                        pacient.getIdUtilizator()
                )
        );
    }

    @Test
    void administratorulNuVedeIstoriculMedical() {
        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenAdministrator,
                        pacient.getIdUtilizator()
                )
        );
    }

    @Test
    void mediculAtribuitPoateInregistraConsultatia() {
        Consultatie rezultat = workflow.inregistreazaConsultatie(
                tokenMedic,
                programare.getIdProgramare(),
                "Diagnostic nou",
                "Nu se recomandă tratament"
        );

        assertEquals(
                programare.getIdProgramare(),
                rezultat.getIdProgramare()
        );

        assertEquals(
                StatusProgramare.FINALIZATA,
                programare.getStatus()
        );

        assertEquals(2, consultatii.toate().size());

        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenMedic,
                        pacient.getIdUtilizator()
                )
        );
    }

    @Test
    void altMedicNuPoateInregistraConsultatia() {
        assertThrows(
                SecurityException.class,
                () -> workflow.inregistreazaConsultatie(
                        tokenAltMedic,
                        programare.getIdProgramare(),
                        "Diagnostic",
                        "Nu se recomandă tratament"
                )
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );

        assertEquals(1, consultatii.toate().size());
    }

    @Test
    void pacientulNuPoateInregistraConsultatia() {
        assertThrows(
                SecurityException.class,
                () -> workflow.inregistreazaConsultatie(
                        tokenPacient,
                        programare.getIdProgramare(),
                        "Diagnostic",
                        "Nu se recomandă tratament"
                )
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );

        assertEquals(1, consultatii.toate().size());
    }

    @Test
    void contulDezactivatNuPoateVedeaIstoricul() {
        pacient.dezactiveaza();

        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenPacient,
                        pacient.getIdUtilizator()
                )
        );
    }
}