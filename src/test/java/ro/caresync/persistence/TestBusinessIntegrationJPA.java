package ro.caresync.persistence;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@ActiveProfiles("test")
@Transactional
class TestBusinessIntegrationJPA {

    @Autowired
    private IProgramareDomainService programareService;

    @Autowired
    private IConsultatieDomainService consultatieService;

    @Autowired
    private IUtilizatorEntityRepository utilizatorRepository;

    @Autowired
    private ICabinetEntityRepository cabinetRepository;

    @Autowired
    private IServiciuMedicalEntityRepository serviciuRepository;

    @Autowired
    private IDisponibilitateRepository disponibilitateRepository;

    @Autowired
    private ProgramareJpaRepository programareRepository;

    @Autowired
    private ConsultatieJpaRepository consultatieRepository;

    @Autowired
    private GeneratorId generatorId;

    @Autowired
    private EntityManager entityManager;

    private Pacient pacient;
    private Medic medic;
    private Cabinet cabinet;
    private ServiciuMedical serviciu;

    private LocalDateTime acum;
    private LocalDateTime inceput;

    @BeforeEach
    void pregateste() {

        acum = LocalDateTime.of(2030, 5, 10, 8, 0);
        inceput = acum.plusDays(1).withHour(10);

        Long idPacient = generatorId.urmatorulId();

        pacient = new Pacient(
                idPacient,
                "Pop",
                "Ana",
                new AdresaEmail(
                        "pacient" + idPacient + "@test.ro"
                ),
                "hash-test",
                "0712345678"
        );

        Long idMedic = generatorId.urmatorulId();

        medic = new Medic(
                idMedic,
                "Stan",
                "Ion",
                new AdresaEmail(
                        "medic" + idMedic + "@test.ro"
                ),
                "hash-test",
                "Cardiologie"
        );

        cabinet = new Cabinet(
                generatorId.urmatorulId(),
                "Cabinet Cardiologie",
                "Etajul 1"
        );

        serviciu = new ServiciuMedical(
                generatorId.urmatorulId(),
                "Consultatie cardiologie",
                30,
                new SumaMonetara(
                        new BigDecimal("200.00"),
                        Currency.getInstance("RON")
                )
        );

        utilizatorRepository.salveaza(pacient);
        utilizatorRepository.salveaza(medic);
        cabinetRepository.salveaza(cabinet);
        serviciuRepository.salveaza(serviciu);

        ProgramLucruMedic programLucru =
                new ProgramLucruMedic(
                        generatorId.urmatorulId(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        new IntervalOrar(
                                inceput.withHour(8),
                                inceput.withHour(16)
                        )
                );

        disponibilitateRepository.salveazaProgramLucru(
                programLucru
        );

        entityManager.flush();
        entityManager.clear();
    }

    private Programare creeazaProgramare() {

        return programareService.creeazaProgramare(
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                serviciu,
                inceput,
                acum
        );
    }

    // TEST 1 - Crearea si persistarea programarii

    @Test
    void creeazaSiPersistaProgramare() {

        Programare programare = creeazaProgramare();

        entityManager.flush();
        entityManager.clear();

        Programare salvata = programareRepository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                pacient.getIdUtilizator(),
                salvata.getIdPacient()
        );

        assertEquals(
                medic.getIdUtilizator(),
                salvata.getIdMedic()
        );

        assertEquals(
                cabinet.getIdCabinet(),
                salvata.getIdCabinet()
        );

        assertEquals(
                serviciu.getIdServiciuMedical(),
                salvata.getIdServiciuMedical()
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                salvata.getStatus()
        );

        assertEquals(
                inceput,
                salvata.getInterval().inceput()
        );

        assertEquals(
                inceput.plusMinutes(30),
                salvata.getInterval().sfarsit()
        );

        assertEquals(
                0,
                new BigDecimal("200.00").compareTo(
                        salvata.getTarifRezervat().valoare()
                )
        );
    }

    // TEST 2 - Verificarea disponibilitatii

    @Test
    void verificaDisponibilitateMedic() {

        boolean disponibil =
                programareService.esteDisponibil(
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        new IntervalOrar(
                                inceput,
                                inceput.plusMinutes(30)
                        )
                );

        assertTrue(disponibil);
    }

    // TEST 3 - Prevenirea suprapunerii programarilor

    @Test
    void respingeProgramariSuprapuse() {

        creeazaProgramare();

        entityManager.flush();
        entityManager.clear();

        boolean disponibil =
                programareService.esteDisponibil(
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        new IntervalOrar(
                                inceput.plusMinutes(10),
                                inceput.plusMinutes(40)
                        )
                );

        assertFalse(disponibil);

        assertThrows(
                IllegalStateException.class,
                () -> programareService.creeazaProgramare(
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        serviciu,
                        inceput.plusMinutes(10),
                        acum
                )
        );
    }

    // TEST 4 - Verificarea programului de lucru

    @Test
    void respingeIntervalInAfaraProgramuluiDeLucru() {

        LocalDateTime inceputInvalid =
                inceput.withHour(18);

        boolean disponibil =
                programareService.esteDisponibil(
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        new IntervalOrar(
                                inceputInvalid,
                                inceputInvalid.plusMinutes(30)
                        )
                );

        assertFalse(disponibil);
    }

    // TEST 5 - Reprogramarea si persistarea modificarii

    @Test
    void reprogrameazaSiPersistaProgramare() {

        Programare programare = creeazaProgramare();

        entityManager.flush();
        entityManager.clear();

        LocalDateTime inceputNou =
                inceput.plusHours(2);

        IntervalOrar intervalNou =
                new IntervalOrar(
                        inceputNou,
                        inceputNou.plusMinutes(30)
                );

        programareService.reprogrameazaProgramare(
                programare.getIdProgramare(),
                intervalNou,
                acum
        );

        entityManager.flush();
        entityManager.clear();

        Programare salvata = programareRepository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                intervalNou,
                salvata.getInterval()
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                salvata.getStatus()
        );
    }

    // TEST 6 - Anularea si eliberarea intervalului

    @Test
    void anuleazaProgramareSiElibereazaInterval() {

        Programare programare = creeazaProgramare();

        entityManager.flush();
        entityManager.clear();

        programareService.anuleazaProgramare(
                programare.getIdProgramare(),
                acum
        );

        entityManager.flush();
        entityManager.clear();

        Programare salvata = programareRepository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                StatusProgramare.ANULATA,
                salvata.getStatus()
        );

        assertTrue(
                programareService.esteDisponibil(
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        salvata.getInterval()
                )
        );
    }

    // TEST 7 - Inregistrarea consultatiei
    // si finalizarea programarii

    @Test
    void inregistreazaConsultatieSiFinalizeazaProgramare() {

        Programare programare = creeazaProgramare();

        entityManager.flush();
        entityManager.clear();

        Consultatie consultatie =
                consultatieService.inregistreazaConsultatie(
                        programare.getIdProgramare(),
                        medic.getIdUtilizator(),
                        inceput.plusMinutes(15),
                        "Hipertensiune arteriala",
                        "Tratament si monitorizare"
                );

        entityManager.flush();
        entityManager.clear();

        Consultatie salvata = consultatieRepository
                .findById(consultatie.getIdConsultatie())
                .orElseThrow();

        Programare programareSalvata = programareRepository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                programare.getIdProgramare(),
                salvata.getIdProgramare()
        );

        assertEquals(
                "Hipertensiune arteriala",
                salvata.getDiagnostic()
        );

        assertEquals(
                "Tratament si monitorizare",
                salvata.getTratament()
        );

        assertEquals(
                StatusProgramare.FINALIZATA,
                programareSalvata.getStatus()
        );
    }

    // TEST 8 - Istoricul medical al pacientului

    @Test
    void verificaIstoricConsultatiiPacient() {

        Programare programare = creeazaProgramare();

        Consultatie consultatie =
                consultatieService.inregistreazaConsultatie(
                        programare.getIdProgramare(),
                        medic.getIdUtilizator(),
                        inceput.plusMinutes(15),
                        "Diagnostic test",
                        "Tratament test"
                );

        entityManager.flush();
        entityManager.clear();

        var istoric = consultatieService.istoricPacient(
                pacient.getIdUtilizator()
        );

        assertEquals(1, istoric.size());

        assertEquals(
                consultatie.getIdConsultatie(),
                istoric.getFirst().getIdConsultatie()
        );
    }
}