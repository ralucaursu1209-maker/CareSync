package ro.caresync.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

class TestConsultatieDomainService {

    private IConsultatieDomainService service;
    private IConsultatieEntityRepository consultatieRepository;
    private IProgramareDomainService programareService;
    private Programare programare;
    private GeneratorId generatorId;

    private Long idPacient;
    private Long idMedic;

    private final LocalDateTime acum =
            LocalDateTime.of(2030, 6, 10, 8, 0);

    @BeforeEach
    void pregateste() {
        generatorId = new GeneratorId();

        IProgramareEntityRepository programareRepository =
                new ProgramareEntityRepositoryImpl();

        IDisponibilitateRepository disponibilitateRepository =
                new DisponibilitateRepositoryImpl();

        consultatieRepository = new ConsultatieEntityRepositoryImpl();

        programareService = new ProgramareDomainServiceImpl(
                programareRepository,
                disponibilitateRepository,
                new ProgramareEntityFactoryImpl(generatorId)
        );

        service = new ConsultatieDomainServiceImpl(
                consultatieRepository,
                programareRepository,
                programareService,
                generatorId
        );

        idPacient = generatorId.urmatorulId();
        idMedic = generatorId.urmatorulId();
        Long idCabinet = generatorId.urmatorulId();

        disponibilitateRepository.salveazaProgramLucru(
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

        ServiciuMedical serviciu = new ServiciuMedical(
                generatorId.urmatorulId(),
                "Consultație",
                30,
                new SumaMonetara(
                        new BigDecimal("200"),
                        Currency.getInstance("RON")
                )
        );

        programare = programareService.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                acum.withHour(10),
                acum
        );
    }

    @Test
    void inregistreazaConsultatiaSiFinalizeazaProgramarea() {
        Consultatie consultatie = service.inregistreazaConsultatie(
                programare.getIdProgramare(),
                idMedic,
                acum.withHour(10).plusMinutes(30),
                "Diagnostic de test",
                "Nu se recomandă tratament"
        );

        assertEquals(
                StatusProgramare.FINALIZATA,
                programare.getStatus()
        );

        assertEquals(
                programare.getIdProgramare(),
                consultatie.getIdProgramare()
        );

        assertEquals(
                consultatie,
                consultatieRepository
                        .cautaDupaProgramare(
                                programare.getIdProgramare()
                        )
                        .orElseThrow()
        );

        assertEquals(
                1,
                service.istoricPacient(idPacient).size()
        );

        assertTrue(
                service.istoricPacient(
                        generatorId.urmatorulId()
                ).isEmpty()
        );
    }

    @Test
    void respingeMediculNeatribuit() {
        assertThrows(
                IllegalStateException.class,
                () -> service.inregistreazaConsultatie(
                        programare.getIdProgramare(),
                        generatorId.urmatorulId(),
                        acum.withHour(11),
                        "Diagnostic de test",
                        "Nu se recomandă tratament"
                )
        );

        verificaFaraModificari();
    }

    @Test
    void respingeConsultatiaInainteDeProgramare() {
        assertThrows(
                IllegalStateException.class,
                () -> service.inregistreazaConsultatie(
                        programare.getIdProgramare(),
                        idMedic,
                        acum.withHour(9),
                        "Diagnostic de test",
                        "Nu se recomandă tratament"
                )
        );

        verificaFaraModificari();
    }

    @Test
    void respingeDiagnosticulGol() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.inregistreazaConsultatie(
                        programare.getIdProgramare(),
                        idMedic,
                        acum.withHour(11),
                        " ",
                        "Nu se recomandă tratament"
                )
        );

        verificaFaraModificari();
    }

    @Test
    void respingeADouaConsultatie() {
        service.inregistreazaConsultatie(
                programare.getIdProgramare(),
                idMedic,
                acum.withHour(11),
                "Diagnostic de test",
                "Nu se recomandă tratament"
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.inregistreazaConsultatie(
                        programare.getIdProgramare(),
                        idMedic,
                        acum.withHour(12),
                        "Alt diagnostic",
                        "Nu se recomandă tratament"
                )
        );

        assertEquals(
                1,
                consultatieRepository.toate().size()
        );

        assertEquals(
                StatusProgramare.FINALIZATA,
                programare.getStatus()
        );
    }

    @Test
    void respingeConsultatiaPentruProgramareAnulata() {
        programareService.anuleazaProgramare(
                programare.getIdProgramare(),
                acum
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.inregistreazaConsultatie(
                        programare.getIdProgramare(),
                        idMedic,
                        acum.withHour(11),
                        "Diagnostic de test",
                        "Nu se recomandă tratament"
                )
        );

        assertTrue(
                consultatieRepository.toate().isEmpty()
        );

        assertEquals(
                StatusProgramare.ANULATA,
                programare.getStatus()
        );
    }

    private void verificaFaraModificari() {
        assertTrue(
                consultatieRepository.toate().isEmpty()
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                programare.getStatus()
        );
    }
}