package ro.caresync.persistence;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ro.caresync.domain.ServiciuMedical;
import ro.caresync.domain.SumaMonetara;
import ro.caresync.services.GeneratorId;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class TestServiciuMedicalJpaRepository {

    @Autowired
    private ServiciuMedicalJpaRepository repository;

    @Autowired
    private GeneratorId generatorId;

    @Autowired
    private EntityManager entityManager;

    private ServiciuMedical creeazaServiciu() {
        return new ServiciuMedical(
                generatorId.urmatorulId(),
                "Consultatie cardiologie",
                30,
                new SumaMonetara(
                        new BigDecimal("200.00"),
                        Currency.getInstance("RON")
                )
        );
    }

    @Test
    void salveazaSiCitesteServiciuMedical() {
        ServiciuMedical serviciu = creeazaServiciu();

        repository.saveAndFlush(serviciu);
        entityManager.clear();

        ServiciuMedical rezultat = repository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertEquals(
                serviciu.getIdServiciuMedical(),
                rezultat.getIdServiciuMedical()
        );

        assertEquals(
                "Consultatie cardiologie",
                rezultat.getDenumire()
        );

        assertEquals(30, rezultat.getDurataMinute());
        assertTrue(rezultat.isActiv());

        assertEquals(
                0,
                new BigDecimal("200.00")
                        .compareTo(rezultat.getTarif().valoare())
        );

        assertEquals(
                Currency.getInstance("RON"),
                rezultat.getTarif().moneda()
        );
    }

    @Test
    void actualizeazaServiciuMedical() {
        ServiciuMedical serviciu = creeazaServiciu();

        repository.saveAndFlush(serviciu);
        entityManager.clear();

        ServiciuMedical serviciuSalvat = repository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        serviciuSalvat.actualizeaza(
                "Consultatie cardiologie extinsa",
                45,
                new SumaMonetara(
                        new BigDecimal("300.00"),
                        Currency.getInstance("RON")
                )
        );

        repository.saveAndFlush(serviciuSalvat);
        entityManager.clear();

        ServiciuMedical rezultat = repository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertEquals(
                "Consultatie cardiologie extinsa",
                rezultat.getDenumire()
        );

        assertEquals(45, rezultat.getDurataMinute());

        assertEquals(
                0,
                new BigDecimal("300.00")
                        .compareTo(rezultat.getTarif().valoare())
        );
    }

    @Test
    void dezactiveazaServiciuMedical() {
        ServiciuMedical serviciu = creeazaServiciu();

        repository.saveAndFlush(serviciu);
        entityManager.clear();

        ServiciuMedical serviciuSalvat = repository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        serviciuSalvat.dezactiveaza();

        repository.saveAndFlush(serviciuSalvat);
        entityManager.clear();

        ServiciuMedical rezultat = repository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertFalse(rezultat.isActiv());
    }

    @Test
    void reactiveazaServiciuMedical() {
        ServiciuMedical serviciu = creeazaServiciu();

        serviciu.dezactiveaza();

        repository.saveAndFlush(serviciu);
        entityManager.clear();

        ServiciuMedical serviciuSalvat = repository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertFalse(serviciuSalvat.isActiv());

        serviciuSalvat.activeaza();

        repository.saveAndFlush(serviciuSalvat);
        entityManager.clear();

        ServiciuMedical rezultat = repository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertTrue(rezultat.isActiv());
    }

    @Test
    void listeazaServiciiMedicale() {
        ServiciuMedical serviciu1 = creeazaServiciu();

        ServiciuMedical serviciu2 = new ServiciuMedical(
                generatorId.urmatorulId(),
                "Consultatie neurologie",
                45,
                new SumaMonetara(
                        new BigDecimal("250.00"),
                        Currency.getInstance("RON")
                )
        );

        repository.saveAndFlush(serviciu1);
        repository.saveAndFlush(serviciu2);

        entityManager.clear();

        var servicii = repository.findAll();

        assertTrue(
                servicii.stream().anyMatch(s ->
                        s.getIdServiciuMedical().equals(
                                serviciu1.getIdServiciuMedical()
                        )
                )
        );

        assertTrue(
                servicii.stream().anyMatch(s ->
                        s.getIdServiciuMedical().equals(
                                serviciu2.getIdServiciuMedical()
                        )
                )
        );
    }

    @Test
    void cautaServiciuMedicalInexistent() {
        Long idInexistent = generatorId.urmatorulId();

        assertTrue(
                repository.findById(idInexistent).isEmpty()
        );
    }

    @Test
    void stergeServiciuMedical() {
        ServiciuMedical serviciu = creeazaServiciu();

        repository.saveAndFlush(serviciu);
        entityManager.clear();

        repository.deleteById(
                serviciu.getIdServiciuMedical()
        );

        repository.flush();
        entityManager.clear();

        assertTrue(
                repository.findById(
                        serviciu.getIdServiciuMedical()
                ).isEmpty()
        );
    }
}