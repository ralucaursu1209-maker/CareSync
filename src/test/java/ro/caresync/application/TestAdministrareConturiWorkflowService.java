package ro.caresync.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import static org.junit.jupiter.api.Assertions.*;

class TestAdministrareConturiWorkflowService {

    private IAdministrareConturiWorkflowService workflow;
    private IUtilizatorEntityRepository utilizatori;
    private IAutentificareService autentificare;
    private GeneratorId generatorId;

    private Administrator administrator;
    private String tokenAdministrator;

    @BeforeEach
    void pregateste() {
        generatorId = new GeneratorId();

        utilizatori = new UtilizatorEntityRepositoryImpl();

        IParolaService parole = new ParolaServiceImpl();

        autentificare = new AutentificareServiceImpl(
                utilizatori, parole
        );

        workflow = new AdministrareConturiWorkflowServiceImpl(
                utilizatori,
                parole,
                autentificare,
                generatorId
        );

        administrator = new Administrator(
                generatorId.urmatorulId(),
                "Dima",
                "Elena",
                new AdresaEmail("admin@example.com"),
                parole.genereazaHash("ParolaAdmin123!")
        );

        utilizatori.salveaza(administrator);

        tokenAdministrator = autentificare.autentifica(
                administrator.getEmail(), "ParolaAdmin123!"
        );
    }

    @Test
    void administratorulCreeazaCeleTreiTipuriDeCont() {
        Pacient pacient = creeazaPacient();

        Medic medic = workflow.creeazaMedic(
                tokenAdministrator,
                "Stan", "Ion",
                new AdresaEmail("medic@example.com"),
                "ParolaMedic123!",
                "Cardiologie"
        );

        Administrator altAdministrator = workflow.creeazaAdministrator(
                tokenAdministrator,
                "Pop", "Maria",
                new AdresaEmail("admin2@example.com"),
                "ParolaAdmin234!"
        );

        assertTrue(pacient.isActiv());
        assertTrue(medic.isActiv());
        assertTrue(altAdministrator.isActiv());
        assertEquals(4, utilizatori.toate().size());
    }

    @Test
    void respingeEmailulDejaFolositInclusivCuMajuscule() {
        creeazaPacient();

        assertThrows(
                IllegalArgumentException.class,
                () -> workflow.creeazaPacient(
                        tokenAdministrator,
                        "Alt", "Pacient",
                        new AdresaEmail("PACIENT@example.com"),
                        "ParolaPacient234!",
                        "0700000002"
                )
        );

        assertEquals(2, utilizatori.toate().size());
    }

    @Test
    void pacientulNuPoateCreaConturi() {
        Pacient pacient = creeazaPacient();
        String tokenPacient = autentificaPacient(pacient);

        assertThrows(
                SecurityException.class,
                () -> workflow.creeazaAdministrator(
                        tokenPacient,
                        "Alt", "Admin",
                        new AdresaEmail("nepermis@example.com"),
                        "ParolaAdmin234!"
                )
        );

        assertEquals(2, utilizatori.toate().size());
    }

    @Test
    void dezactivareaPastreazaContulInRepository() {
        Pacient pacient = creeazaPacient();

        workflow.dezactiveazaCont(
                tokenAdministrator,
                pacient.getIdUtilizator()
        );

        assertFalse(pacient.isActiv());

        assertTrue(
                utilizatori.cautaDupaId(
                        pacient.getIdUtilizator()
                ).isPresent()
        );
    }

    @Test
    void ultimulAdministratorNuPoateFiDezactivat() {
        assertThrows(
                IllegalStateException.class,
                () -> workflow.dezactiveazaCont(
                        tokenAdministrator,
                        administrator.getIdUtilizator()
                )
        );

        assertTrue(administrator.isActiv());
    }

    @Test
    void administratorulDezactivatNuPoateCreaConturi() {
        Administrator altAdministrator = workflow.creeazaAdministrator(
                tokenAdministrator,
                "Pop", "Maria",
                new AdresaEmail("admin2@example.com"),
                "ParolaAdmin234!"
        );

        String tokenAltAdministrator = autentificare.autentifica(
                altAdministrator.getEmail(), "ParolaAdmin234!"
        );

        workflow.dezactiveazaCont(
                tokenAltAdministrator,
                administrator.getIdUtilizator()
        );

        assertThrows(
                SecurityException.class,
                this::creeazaPacient
        );

        assertEquals(2, utilizatori.toate().size());
    }

    @Test
    void administratorulModificaPacientul() {
        Pacient pacient = creeazaPacient();

        workflow.modificaPacient(
                tokenAdministrator,
                pacient.getIdUtilizator(),
                "Ionescu",
                "Ioana",
                new AdresaEmail("ioana@example.com"),
                "0700000099"
        );

        assertEquals("Ionescu", pacient.getNume());
        assertEquals("Ioana", pacient.getPrenume());

        assertEquals(
                new AdresaEmail("ioana@example.com"),
                pacient.getEmail()
        );

        assertEquals("0700000099", pacient.getTelefon());

        assertTrue(
                utilizatori.cautaDupaEmail(
                        new AdresaEmail("pacient@example.com")
                ).isEmpty()
        );

        assertEquals(
                pacient.getIdUtilizator(),
                utilizatori.cautaDupaEmail(
                        new AdresaEmail("ioana@example.com")
                ).orElseThrow().getIdUtilizator()
        );
    }

    @Test
    void emailulDuplicatNuModificaDatelePacientului() {
        Pacient pacient = creeazaPacient();

        assertThrows(
                IllegalArgumentException.class,
                () -> workflow.modificaPacient(
                        tokenAdministrator,
                        pacient.getIdUtilizator(),
                        "Alt nume",
                        "Alt prenume",
                        administrator.getEmail(),
                        "0700000099"
                )
        );

        assertEquals("Pop", pacient.getNume());
        assertEquals("Ana", pacient.getPrenume());

        assertEquals(
                new AdresaEmail("pacient@example.com"),
                pacient.getEmail()
        );

        assertEquals("0700000001", pacient.getTelefon());
    }

    @Test
    void telefonulInvalidNuProduceActualizarePartiala() {
        Pacient pacient = creeazaPacient();

        assertThrows(
                IllegalArgumentException.class,
                () -> workflow.modificaPacient(
                        tokenAdministrator,
                        pacient.getIdUtilizator(),
                        "Alt nume",
                        "Alt prenume",
                        new AdresaEmail("nou@example.com"),
                        " "
                )
        );

        assertEquals("Pop", pacient.getNume());
        assertEquals("Ana", pacient.getPrenume());

        assertEquals(
                new AdresaEmail("pacient@example.com"),
                pacient.getEmail()
        );

        assertEquals("0700000001", pacient.getTelefon());
    }

    @Test
    void administratorulModificaMedicul() {
        Medic medic = workflow.creeazaMedic(
                tokenAdministrator,
                "Stan", "Ion",
                new AdresaEmail("medic@example.com"),
                "ParolaMedic123!",
                "Cardiologie"
        );

        workflow.modificaMedic(
                tokenAdministrator,
                medic.getIdUtilizator(),
                "Stan",
                "Ioan",
                new AdresaEmail("ioan@example.com"),
                "Dermatologie"
        );

        assertEquals("Ioan", medic.getPrenume());
        assertEquals("Dermatologie", medic.getSpecializare());

        assertEquals(
                new AdresaEmail("ioan@example.com"),
                medic.getEmail()
        );
    }

    @Test
    void administratorulIsiPoateModificaDatele() {
        workflow.modificaAdministrator(
                tokenAdministrator,
                administrator.getIdUtilizator(),
                "Dima",
                "Elena Maria",
                new AdresaEmail("elena@example.com")
        );

        assertEquals("Elena Maria", administrator.getPrenume());

        assertEquals(
                new AdresaEmail("elena@example.com"),
                administrator.getEmail()
        );

        assertTrue(administrator.isActiv());

        assertEquals(
                administrator.getIdUtilizator(),
                autentificare.utilizatorAutentificat(
                        tokenAdministrator
                )
        );
    }

    @Test
    void pacientulNuPoateModificaConturi() {
        Pacient pacient = creeazaPacient();
        String tokenPacient = autentificaPacient(pacient);

        assertThrows(
                SecurityException.class,
                () -> workflow.modificaPacient(
                        tokenPacient,
                        pacient.getIdUtilizator(),
                        "Alt nume",
                        "Alt prenume",
                        new AdresaEmail("nou@example.com"),
                        "0700000099"
                )
        );

        assertEquals("Pop", pacient.getNume());
        assertEquals("Ana", pacient.getPrenume());
    }

    private Pacient creeazaPacient() {
        return workflow.creeazaPacient(
                tokenAdministrator,
                "Pop", "Ana",
                new AdresaEmail("pacient@example.com"),
                "ParolaPacient123!",
                "0700000001"
        );
    }

    private String autentificaPacient(Pacient pacient) {
        return autentificare.autentifica(
                pacient.getEmail(), "ParolaPacient123!"
        );
    }
}