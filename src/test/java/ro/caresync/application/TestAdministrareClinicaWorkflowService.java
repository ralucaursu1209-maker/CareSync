package ro.caresync.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class TestAdministrareClinicaWorkflowService {

    private IAdministrareClinicaWorkflowService workflow;
    private ICabinetEntityRepository cabinete;
    private IServiciuMedicalEntityRepository servicii;
    private IDisponibilitateRepository disponibilitate;
    private IProgramareEntityRepository programari;
    private IProgramareDomainService programareService;

    private Administrator administrator;
    private Pacient pacient;
    private Medic medic;

    private String tokenAdministrator;
    private String tokenPacient;
    private String tokenMedic;

    private LocalDateTime ziTest;
    private GeneratorId generatorId;

    @BeforeEach
    void pregateste() {
        generatorId = new GeneratorId();

        IUtilizatorEntityRepository utilizatori =
                new UtilizatorEntityRepositoryImpl();

        cabinete = new CabinetEntityRepositoryImpl();
        servicii = new ServiciuMedicalEntityRepositoryImpl();
        disponibilitate = new DisponibilitateRepositoryImpl();
        programari = new ProgramareEntityRepositoryImpl();

        programareService = new ProgramareDomainServiceImpl(
                programari,
                disponibilitate,
                new ProgramareEntityFactoryImpl(generatorId)
        );

        IParolaService parole = new ParolaServiceImpl();

        IAutentificareService autentificare =
                new AutentificareServiceImpl(utilizatori, parole);

        workflow = new AdministrareClinicaWorkflowServiceImpl(
                utilizatori,
                cabinete,
                servicii,
                autentificare,
                disponibilitate,
                programari,
                programareService,
                generatorId
        );

        String hash = parole.genereazaHash("ParolaTest123!");

        administrator = new Administrator(
                generatorId.urmatorulId(),
                "Dima",
                "Elena",
                new AdresaEmail("admin@example.com"),
                hash
        );

        pacient = new Pacient(
                generatorId.urmatorulId(),
                "Pop",
                "Ana",
                new AdresaEmail("pacient@example.com"),
                hash,
                "0700000001"
        );

        medic = new Medic(
                generatorId.urmatorulId(),
                "Stan",
                "Ion",
                new AdresaEmail("medic@example.com"),
                hash,
                "Cardiologie"
        );

        utilizatori.salveaza(administrator);
        utilizatori.salveaza(pacient);
        utilizatori.salveaza(medic);

        tokenAdministrator = autentificare.autentifica(
                administrator.getEmail(), "ParolaTest123!"
        );

        tokenPacient = autentificare.autentifica(
                pacient.getEmail(), "ParolaTest123!"
        );

        tokenMedic = autentificare.autentifica(
                medic.getEmail(), "ParolaTest123!"
        );

        ziTest = LocalDateTime.now()
                .plusDays(2)
                .withHour(0)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
    }

    @Test
    void administratorulAdaugaCabinet() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        assertEquals("Cabinet 1", cabinet.getDenumire());
        assertTrue(cabinete.cautaDupaId(cabinet.getIdCabinet()).isPresent());
    }

    @Test
    void administratorulModificaCabinet() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        workflow.modificaCabinet(
                tokenAdministrator,
                cabinet.getIdCabinet(),
                "Cabinet cardiologie",
                "Etaj 2"
        );

        assertEquals("Cabinet cardiologie", cabinet.getDenumire());
        assertEquals("Etaj 2", cabinet.getLocatie());
        assertEquals(1, cabinete.toate().size());
    }

    @Test
    void administratorulAdaugaSiModificaServiciu() {
        ServiciuMedical serviciu = workflow.adaugaServiciuMedical(
                tokenAdministrator, "Consultație", 30, tarif("200")
        );

        workflow.modificaServiciuMedical(
                tokenAdministrator,
                serviciu.getIdServiciuMedical(),
                "Consultație cardiologie",
                45,
                tarif("250")
        );

        assertEquals("Consultație cardiologie", serviciu.getDenumire());
        assertEquals(45, serviciu.getDurataMinute());
        assertEquals(tarif("250"), serviciu.getTarif());
        assertEquals(1, servicii.toate().size());
    }

    @Test
    void administratorulDezactiveazaSiReactiveazaServiciu() {
        ServiciuMedical serviciu = workflow.adaugaServiciuMedical(
                tokenAdministrator, "Consultație", 30, tarif("200")
        );

        workflow.dezactiveazaServiciuMedical(
                tokenAdministrator, serviciu.getIdServiciuMedical()
        );

        assertFalse(serviciu.isActiv());

        workflow.activeazaServiciuMedical(
                tokenAdministrator, serviciu.getIdServiciuMedical()
        );

        assertTrue(serviciu.isActiv());
    }

    @Test
    void pacientulNuPoateAdaugaCabinet() {
        assertThrows(
                SecurityException.class,
                () -> workflow.adaugaCabinet(
                        tokenPacient, "Cabinet 1", "Etaj 1"
                )
        );

        assertTrue(cabinete.toate().isEmpty());
    }

    @Test
    void mediculNuPoateAdaugaServiciu() {
        assertThrows(
                SecurityException.class,
                () -> workflow.adaugaServiciuMedical(
                        tokenMedic, "Consultație", 30, tarif("200")
                )
        );

        assertTrue(servicii.toate().isEmpty());
    }

    @Test
    void administratorulDezactivatNuPoateModifica() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        administrator.dezactiveaza();

        assertThrows(
                SecurityException.class,
                () -> workflow.modificaCabinet(
                        tokenAdministrator,
                        cabinet.getIdCabinet(),
                        "Alt nume",
                        "Etaj 2"
                )
        );

        assertEquals("Cabinet 1", cabinet.getDenumire());
        assertEquals("Etaj 1", cabinet.getLocatie());
    }

    @Test
    void modificareaInvalidaPastreazaServiciulInitial() {
        ServiciuMedical serviciu = workflow.adaugaServiciuMedical(
                tokenAdministrator, "Consultație", 30, tarif("200")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> workflow.modificaServiciuMedical(
                        tokenAdministrator,
                        serviciu.getIdServiciuMedical(),
                        "Altă consultație",
                        0,
                        tarif("300")
                )
        );

        assertEquals("Consultație", serviciu.getDenumire());
        assertEquals(30, serviciu.getDurataMinute());
        assertEquals(tarif("200"), serviciu.getTarif());
    }

    @Test
    void administratorulAdaugaProgramDeLucru() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        ProgramLucruMedic program = workflow.adaugaProgramLucru(
                tokenAdministrator,
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(9, 17)
        );

        assertTrue(
                disponibilitate.cautaProgramDupaId(
                        program.getIdProgramLucru()
                ).isPresent()
        );

        assertEquals(medic.getIdUtilizator(), program.getIdMedic());
    }

    @Test
    void respingeProgrameleSuprapuse() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        workflow.adaugaProgramLucru(
                tokenAdministrator,
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(9, 12)
        );

        assertThrows(
                IllegalStateException.class,
                () -> workflow.adaugaProgramLucru(
                        tokenAdministrator,
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        interval(11, 15)
                )
        );

        assertEquals(1, disponibilitate.toateProgramele().size());
    }

    @Test
    void indisponibilitateaBlocheazaRezervarea() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        workflow.adaugaProgramLucru(
                tokenAdministrator,
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(9, 17)
        );

        workflow.adaugaIndisponibilitateMedic(
                tokenAdministrator,
                medic.getIdUtilizator(),
                interval(10, 11),
                "Concediu"
        );

        assertFalse(programareService.esteDisponibil(
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(10, 11)
        ));

        assertTrue(programareService.esteDisponibil(
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(11, 12)
        ));
    }

    @Test
    void indisponibilitateaNuPoateAcoperiOProgramareActiva() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        workflow.adaugaProgramLucru(
                tokenAdministrator,
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(9, 17)
        );

        ServiciuMedical serviciu = workflow.adaugaServiciuMedical(
                tokenAdministrator, "Consultație", 30, tarif("200")
        );

        Programare programare = programareService.creeazaProgramare(
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                serviciu,
                interval(10, 11).inceput(),
                LocalDateTime.now()
        );

        assertThrows(
                IllegalStateException.class,
                () -> workflow.adaugaIndisponibilitateCabinet(
                        tokenAdministrator,
                        cabinet.getIdCabinet(),
                        interval(10, 11),
                        "Mentenanță"
                )
        );

        assertTrue(
                disponibilitate.cautaIndisponibilitatiCabinet(
                        cabinet.getIdCabinet()
                ).isEmpty()
        );

        assertEquals(StatusProgramare.ACTIVA, programare.getStatus());
    }

    @Test
    void modificareaProgramuluiPastreazaRezervarileExistente() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        ProgramLucruMedic program = workflow.adaugaProgramLucru(
                tokenAdministrator,
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(9, 17)
        );

        ServiciuMedical serviciu = workflow.adaugaServiciuMedical(
                tokenAdministrator, "Consultație", 30, tarif("200")
        );

        programareService.creeazaProgramare(
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                serviciu,
                interval(10, 11).inceput(),
                LocalDateTime.now()
        );

        IntervalOrar initial = program.getInterval();

        assertThrows(
                IllegalStateException.class,
                () -> workflow.modificaProgramLucru(
                        tokenAdministrator,
                        program.getIdProgramLucru(),
                        cabinet.getIdCabinet(),
                        interval(12, 17)
                )
        );

        assertEquals(initial, program.getInterval());
        assertEquals(1, programari.toate().size());
    }

    @Test
    void administratorulModificaSiEliminaIndisponibilitatea() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        PerioadaIndisponibilitate perioada =
                workflow.adaugaIndisponibilitateCabinet(
                        tokenAdministrator,
                        cabinet.getIdCabinet(),
                        interval(10, 11),
                        "Mentenanță"
                );

        workflow.modificaIndisponibilitate(
                tokenAdministrator,
                perioada.getIdIndisponibilitate(),
                interval(12, 13),
                "Mentenanță reprogramată"
        );

        assertEquals(interval(12, 13), perioada.getInterval());
        assertEquals(
                "Mentenanță reprogramată",
                perioada.getMotiv()
        );

        workflow.eliminaIndisponibilitate(
                tokenAdministrator, perioada.getIdIndisponibilitate()
        );

        assertTrue(
                disponibilitate.cautaIndisponibilitateDupaId(
                        perioada.getIdIndisponibilitate()
                ).isEmpty()
        );
    }

    @Test
    void mediculNuPoateAdaugaProgramDeLucru() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        assertThrows(
                SecurityException.class,
                () -> workflow.adaugaProgramLucru(
                        tokenMedic,
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        interval(9, 17)
                )
        );

        assertTrue(disponibilitate.toateProgramele().isEmpty());
    }

    private IntervalOrar interval(int oraInceput, int oraSfarsit) {
        return new IntervalOrar(
                ziTest.withHour(oraInceput),
                ziTest.withHour(oraSfarsit)
        );
    }

    private SumaMonetara tarif(String valoare) {
        return new SumaMonetara(
                new BigDecimal(valoare),
                Currency.getInstance("RON")
        );
    }
    @Test
    void raportulNumaraStarileSiRespectaLimitelePerioadei() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        Programare activa = rezervarePentruRaport(cabinet, 9);
        Programare anulata = rezervarePentruRaport(cabinet, 10);
        Programare finalizata = rezervarePentruRaport(cabinet, 11);

        anulata.anuleaza();
        finalizata.finalizeaza();

        // Începe exact la sfârșitul perioadei: nu intră în raport.
        rezervarePentruRaport(cabinet, 12);

        RaportProgramari raport = workflow.raportProgramari(
                tokenAdministrator,
                interval(9, 12)
        );

        assertEquals(3, raport.total());
        assertEquals(1, raport.active());
        assertEquals(1, raport.anulate());
        assertEquals(1, raport.finalizate());
        assertEquals(StatusProgramare.ACTIVA, activa.getStatus());
    }

    @Test
    void ocupareaExcludeIndisponibilitatileSiProgramarileAnulate() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        workflow.adaugaProgramLucru(
                tokenAdministrator,
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(9, 13)
        );

        workflow.adaugaIndisponibilitateMedic(
                tokenAdministrator,
                medic.getIdUtilizator(),
                interval(11, 12),
                "Pauză"
        );

        workflow.adaugaIndisponibilitateCabinet(
                tokenAdministrator,
                cabinet.getIdCabinet(),
                interval(12, 13),
                "Mentenanță"
        );

        Programare finalizata = rezervarePentruRaport(cabinet, 9);
        finalizata.finalizeaza();

        Programare anulata = rezervarePentruRaport(cabinet, 10);
        anulata.anuleaza();

        // Disponibil: 09–11 = 120 minute.
        // Ocupat: 09–09:30 = 30 minute.
        assertEquals(
                25.0,
                workflow.gradOcupareCabinet(
                        tokenAdministrator,
                        cabinet.getIdCabinet(),
                        interval(9, 13)
                ),
                0.0001
        );
    }

    @Test
    void ocupareaIaDoarParteaDinPerioadaSelectata() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        workflow.adaugaProgramLucru(
                tokenAdministrator,
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                interval(9, 11)
        );

        rezervarePentruRaport(cabinet, 9);

        IntervalOrar perioada = new IntervalOrar(
                ziTest.withHour(9).plusMinutes(15),
                ziTest.withHour(10).plusMinutes(15)
        );

        // Din rezervarea 09–09:30 intră numai 15 minute.
        assertEquals(
                25.0,
                workflow.gradOcupareCabinet(
                        tokenAdministrator,
                        cabinet.getIdCabinet(),
                        perioada
                ),
                0.0001
        );
    }

    @Test
    void cabinetulFaraProgramAreOcupareZero() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        assertEquals(
                0.0,
                workflow.gradOcupareCabinet(
                        tokenAdministrator,
                        cabinet.getIdCabinet(),
                        interval(9, 17)
                ),
                0.0001
        );
    }

    @Test
    void pacientulNuPoateConsultaRapoarteAdministrative() {
        Cabinet cabinet = workflow.adaugaCabinet(
                tokenAdministrator, "Cabinet 1", "Etaj 1"
        );

        assertThrows(
                SecurityException.class,
                () -> workflow.raportProgramari(
                        tokenPacient, interval(9, 17)
                )
        );

        assertThrows(
                SecurityException.class,
                () -> workflow.gradOcupareCabinet(
                        tokenPacient,
                        cabinet.getIdCabinet(),
                        interval(9, 17)
                )
        );
    }

    private Programare rezervarePentruRaport(
            Cabinet cabinet,
            int ora
    ) {
        LocalDateTime inceput = ziTest.withHour(ora);

        Programare programare = new Programare(
                generatorId.urmatorulId(),
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                generatorId.urmatorulId(),
                new IntervalOrar(
                        inceput, inceput.plusMinutes(30)
                ),
                tarif("200"),
                ziTest.minusDays(1)
        );

        return programari.salveaza(programare);
    }
}
