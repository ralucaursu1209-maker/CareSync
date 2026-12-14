package ro.caresync.persistence;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ro.caresync.domain.*;
import ro.caresync.services.GeneratorId;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class TestConsultatieJpaRepository {

    @Autowired
    private ConsultatieJpaRepository repository;

    @Autowired
    private ProgramareJpaRepository programareRepository;

    @Autowired
    private UtilizatorJpaRepository utilizatorRepository;

    @Autowired
    private CabinetJpaRepository cabinetRepository;

    @Autowired
    private ServiciuMedicalJpaRepository serviciuRepository;

    @Autowired
    private GeneratorId generatorId;

    @Autowired
    private EntityManager entityManager;

    private Programare programare;

    private LocalDateTime dataConsultatiei;

    @BeforeEach
    void initializare() {

        LocalDateTime acum =
                LocalDateTime.of(2030, 5, 10, 8, 0);

        LocalDateTime inceput = acum.plusDays(1);

        dataConsultatiei = inceput.plusMinutes(15);

        Long idPacient = generatorId.urmatorulId();

        Pacient pacient = new Pacient(
                idPacient,
                "Popescu",
                "Maria",
                new AdresaEmail(
                        "pacient" + idPacient + "@test.ro"
                ),
                "hash-test",
                "0712345678"
        );

        Long idMedic = generatorId.urmatorulId();

        Medic medic = new Medic(
                idMedic,
                "Ionescu",
                "Andrei",
                new AdresaEmail(
                        "medic" + idMedic + "@test.ro"
                ),
                "hash-test",
                "Cardiologie"
        );

        Cabinet cabinet = new Cabinet(
                generatorId.urmatorulId(),
                "Cabinet Cardiologie",
                "Etajul 1"
        );

        ServiciuMedical serviciu = new ServiciuMedical(
                generatorId.urmatorulId(),
                "Consultatie cardiologie",
                30,
                new SumaMonetara(
                        new BigDecimal("200.00"),
                        Currency.getInstance("RON")
                )
        );

        utilizatorRepository.saveAndFlush(pacient);
        utilizatorRepository.saveAndFlush(medic);
        cabinetRepository.saveAndFlush(cabinet);
        serviciuRepository.saveAndFlush(serviciu);

        programare = new Programare(
                generatorId.urmatorulId(),
                pacient.getIdUtilizator(),
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                serviciu.getIdServiciuMedical(),
                new IntervalOrar(
                        inceput,
                        inceput.plusMinutes(30)
                ),
                serviciu.getTarif(),
                acum
        );

        programareRepository.saveAndFlush(programare);

        entityManager.clear();
    }

    private Consultatie creeazaConsultatie() {

        return new Consultatie(
                generatorId.urmatorulId(),
                programare.getIdProgramare(),
                dataConsultatiei,
                "Hipertensiune arteriala",
                "Tratament medicamentos si monitorizare"
        );
    }

    @Test
    void salveazaSiCitesteConsultatie() {

        Consultatie consultatie = creeazaConsultatie();

        repository.saveAndFlush(consultatie);
        entityManager.clear();

        Consultatie rezultat = repository
                .findById(consultatie.getIdConsultatie())
                .orElseThrow();

        assertEquals(
                consultatie.getIdConsultatie(),
                rezultat.getIdConsultatie()
        );

        assertEquals(
                programare.getIdProgramare(),
                rezultat.getIdProgramare()
        );

        assertEquals(
                dataConsultatiei,
                rezultat.getDataConsultatiei()
        );

        assertEquals(
                "Hipertensiune arteriala",
                rezultat.getDiagnostic()
        );

        assertEquals(
                "Tratament medicamentos si monitorizare",
                rezultat.getTratament()
        );
    }

    @Test
    void cautaConsultatieDupaProgramare() {

        Consultatie consultatie = creeazaConsultatie();

        repository.saveAndFlush(consultatie);
        entityManager.clear();

        Consultatie rezultat = repository
                .findByIdProgramare(
                        programare.getIdProgramare()
                )
                .orElseThrow();

        assertEquals(
                consultatie.getIdConsultatie(),
                rezultat.getIdConsultatie()
        );
    }

    @Test
    void cautaConsultatieInexistenta() {

        Long idInexistent = generatorId.urmatorulId();

        assertTrue(
                repository.findById(idInexistent).isEmpty()
        );
    }

    @Test
    void cautaConsultatiePentruProgramareFaraConsultatie() {

        assertTrue(
                repository.findByIdProgramare(
                        programare.getIdProgramare()
                ).isEmpty()
        );
    }

    @Test
    void listeazaConsultatii() {

        Consultatie consultatie = creeazaConsultatie();

        repository.saveAndFlush(consultatie);
        entityManager.clear();

        var consultatii = repository.findAll();

        assertTrue(
                consultatii.stream().anyMatch(c ->
                        c.getIdConsultatie().equals(
                                consultatie.getIdConsultatie()
                        )
                )
        );
    }

    @Test
    void respingeDouaConsultatiiPentruAceeasiProgramare() {

        Consultatie consultatie1 = creeazaConsultatie();

        repository.saveAndFlush(consultatie1);

        entityManager.clear();

        Consultatie consultatie2 = creeazaConsultatie();

        assertThrows(
                org.springframework.dao.DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(consultatie2)
        );
    }

    @Test
    void stergeConsultatie() {

        Consultatie consultatie = creeazaConsultatie();

        repository.saveAndFlush(consultatie);
        entityManager.clear();

        repository.deleteById(
                consultatie.getIdConsultatie()
        );

        repository.flush();
        entityManager.clear();

        assertTrue(
                repository.findById(
                        consultatie.getIdConsultatie()
                ).isEmpty()
        );

        assertTrue(
                programareRepository.findById(
                        programare.getIdProgramare()
                ).isPresent()
        );
    }
}