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
class TestProgramareJpaRepository {

    @Autowired
    private ProgramareJpaRepository repository;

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

    private Pacient pacient;
    private Medic medic;
    private Cabinet cabinet;
    private ServiciuMedical serviciu;

    private LocalDateTime acum;
    private LocalDateTime inceput;

    @BeforeEach
    void initializare() {

        acum = LocalDateTime.of(2030, 5, 10, 8, 0);
        inceput = acum.plusDays(1);

        Long idPacient = generatorId.urmatorulId();

        pacient = new Pacient(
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

        medic = new Medic(
                idMedic,
                "Ionescu",
                "Andrei",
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

        utilizatorRepository.saveAndFlush(pacient);
        utilizatorRepository.saveAndFlush(medic);
        cabinetRepository.saveAndFlush(cabinet);
        serviciuRepository.saveAndFlush(serviciu);

        entityManager.clear();
    }

    private Programare creeazaProgramare() {

        return new Programare(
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
    }

    @Test
    void salveazaSiCitesteProgramare() {

        Programare programare = creeazaProgramare();

        repository.saveAndFlush(programare);
        entityManager.clear();

        Programare rezultat = repository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                programare.getIdProgramare(),
                rezultat.getIdProgramare()
        );

        assertEquals(
                pacient.getIdUtilizator(),
                rezultat.getIdPacient()
        );

        assertEquals(
                medic.getIdUtilizator(),
                rezultat.getIdMedic()
        );

        assertEquals(
                cabinet.getIdCabinet(),
                rezultat.getIdCabinet()
        );

        assertEquals(
                serviciu.getIdServiciuMedical(),
                rezultat.getIdServiciuMedical()
        );

        assertEquals(
                inceput,
                rezultat.getInterval().inceput()
        );

        assertEquals(
                inceput.plusMinutes(30),
                rezultat.getInterval().sfarsit()
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                rezultat.getStatus()
        );

        assertEquals(
                0,
                new BigDecimal("200.00").compareTo(
                        rezultat.getTarifRezervat().valoare()
                )
        );

        assertEquals(
                Currency.getInstance("RON"),
                rezultat.getTarifRezervat().moneda()
        );
    }

    @Test
    void cautaProgramariDupaPacient() {

        Programare programare = creeazaProgramare();

        repository.saveAndFlush(programare);
        entityManager.clear();

        var programari = repository.findByIdPacient(
                pacient.getIdUtilizator()
        );

        assertEquals(1, programari.size());

        assertEquals(
                programare.getIdProgramare(),
                programari.getFirst().getIdProgramare()
        );
    }

    @Test
    void cautaProgramariDupaMedic() {

        Programare programare = creeazaProgramare();

        repository.saveAndFlush(programare);
        entityManager.clear();

        var programari = repository.findByIdMedic(
                medic.getIdUtilizator()
        );

        assertEquals(1, programari.size());

        assertEquals(
                programare.getIdProgramare(),
                programari.getFirst().getIdProgramare()
        );
    }

    @Test
    void anuleazaProgramare() {

        Programare programare = creeazaProgramare();

        repository.saveAndFlush(programare);
        entityManager.clear();

        Programare programareSalvata = repository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        programareSalvata.anuleaza();

        repository.saveAndFlush(programareSalvata);
        entityManager.clear();

        Programare rezultat = repository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                StatusProgramare.ANULATA,
                rezultat.getStatus()
        );
    }

    @Test
    void reprogrameazaProgramare() {

        Programare programare = creeazaProgramare();

        repository.saveAndFlush(programare);
        entityManager.clear();

        Programare programareSalvata = repository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        LocalDateTime inceputNou = inceput.plusDays(2);

        IntervalOrar intervalNou = new IntervalOrar(
                inceputNou,
                inceputNou.plusMinutes(30)
        );

        programareSalvata.reprogrameaza(
                intervalNou,
                acum
        );

        repository.saveAndFlush(programareSalvata);
        entityManager.clear();

        Programare rezultat = repository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                inceputNou,
                rezultat.getInterval().inceput()
        );

        assertEquals(
                inceputNou.plusMinutes(30),
                rezultat.getInterval().sfarsit()
        );

        assertEquals(
                StatusProgramare.ACTIVA,
                rezultat.getStatus()
        );
    }

    @Test
    void finalizeazaProgramare() {

        Programare programare = creeazaProgramare();

        repository.saveAndFlush(programare);
        entityManager.clear();

        Programare programareSalvata = repository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        programareSalvata.finalizeaza();

        repository.saveAndFlush(programareSalvata);
        entityManager.clear();

        Programare rezultat = repository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                StatusProgramare.FINALIZATA,
                rezultat.getStatus()
        );
    }

    @Test
    void cautaProgramareInexistenta() {

        Long idInexistent = generatorId.urmatorulId();

        assertTrue(
                repository.findById(idInexistent).isEmpty()
        );
    }

    @Test
    void stergeProgramare() {

        Programare programare = creeazaProgramare();

        repository.saveAndFlush(programare);
        entityManager.clear();

        repository.deleteById(
                programare.getIdProgramare()
        );

        repository.flush();
        entityManager.clear();

        assertTrue(
                repository.findById(
                        programare.getIdProgramare()
                ).isEmpty()
        );
    }
}