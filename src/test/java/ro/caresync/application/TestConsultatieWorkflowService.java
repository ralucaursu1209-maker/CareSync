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

class TestConsultatieWorkflowService {

    private IConsultatieWorkflowService workflow;
    private IConsultatieEntityRepository consultatii;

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
                        new ProgramareEntityFactoryImpl()
                );

        IConsultatieDomainService consultatieService =
                new ConsultatieDomainServiceImpl(
                        consultatii,
                        programari,
                        programareService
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

        altMedic = new Medic(
                UUID.randomUUID(), "Dima", "Ion",
                new AdresaEmail("altmedic@example.com"),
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

        UUID cabinetId = UUID.randomUUID();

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
                UUID.randomUUID(),
                pacient.getId(),
                medic.getId(),
                cabinetId,
                UUID.randomUUID(),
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
                        anterioara.getId(),
                        medic.getId(),
                        inceput.minusDays(2).plusMinutes(30),
                        "Diagnostic anterior",
                        "Nu se recomandă tratament"
                );

        programare = new Programare(
                UUID.randomUUID(),
                pacient.getId(),
                medic.getId(),
                cabinetId,
                UUID.randomUUID(),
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
                consultatieAnterioara.getId(),
                workflow.vizualizeazaIstoric(
                        tokenPacient, pacient.getId()
                ).getFirst().getId()
        );
    }

    @Test
    void pacientulNuVedeIstoriculAltuia() {
        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenAltPacient, pacient.getId()
                )
        );
    }

    @Test
    void mediculCuProgramareActivaVedeIstoricul() {
        assertEquals(
                1,
                workflow.vizualizeazaIstoric(
                        tokenMedic, pacient.getId()
                ).size()
        );
    }

    @Test
    void mediculFaraProgramareNuVedeIstoricul() {
        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenAltMedic, pacient.getId()
                )
        );
    }

    @Test
    void administratorulNuVedeIstoriculMedical() {
        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenAdministrator, pacient.getId()
                )
        );
    }

    @Test
    void mediculAtribuitPoateInregistraConsultatia() {
        Consultatie rezultat = workflow.inregistreazaConsultatie(
                tokenMedic,
                programare.getId(),
                "Diagnostic nou",
                "Nu se recomandă tratament"
        );

        assertEquals(programare.getId(), rezultat.getProgramareId());
        assertEquals(StatusProgramare.FINALIZATA, programare.getStatus());
        assertEquals(2, consultatii.toate().size());

        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenMedic, pacient.getId()
                )
        );
    }

    @Test
    void altMedicNuPoateInregistraConsultatia() {
        assertThrows(
                SecurityException.class,
                () -> workflow.inregistreazaConsultatie(
                        tokenAltMedic,
                        programare.getId(),
                        "Diagnostic",
                        "Nu se recomandă tratament"
                )
        );

        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
        assertEquals(1, consultatii.toate().size());
    }

    @Test
    void pacientulNuPoateInregistraConsultatia() {
        assertThrows(
                SecurityException.class,
                () -> workflow.inregistreazaConsultatie(
                        tokenPacient,
                        programare.getId(),
                        "Diagnostic",
                        "Nu se recomandă tratament"
                )
        );

        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
        assertEquals(1, consultatii.toate().size());
    }

    @Test
    void contulDezactivatNuPoateVedeaIstoricul() {
        pacient.dezactiveaza();

        assertThrows(
                SecurityException.class,
                () -> workflow.vizualizeazaIstoric(
                        tokenPacient, pacient.getId()
                )
        );
    }
}