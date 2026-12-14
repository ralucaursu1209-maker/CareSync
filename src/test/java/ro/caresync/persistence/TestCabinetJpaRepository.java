package ro.caresync.persistence;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ro.caresync.domain.Cabinet;
import ro.caresync.services.GeneratorId;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class TestCabinetJpaRepository {

    @Autowired
    private CabinetJpaRepository repository;

    @Autowired
    private GeneratorId generatorId;

    @Autowired
    private EntityManager entityManager;

    private Cabinet creeazaCabinet() {
        return new Cabinet(
                generatorId.urmatorulId(),
                "Cabinet Cardiologie",
                "Etajul 1, camera 10"
        );
    }

    @Test
    void salveazaSiCitesteCabinet() {
        Cabinet cabinet = creeazaCabinet();

        repository.saveAndFlush(cabinet);
        entityManager.clear();

        Cabinet rezultat = repository
                .findById(cabinet.getIdCabinet())
                .orElseThrow();

        assertEquals(
                cabinet.getIdCabinet(),
                rezultat.getIdCabinet()
        );

        assertEquals(
                "Cabinet Cardiologie",
                rezultat.getDenumire()
        );

        assertEquals(
                "Etajul 1, camera 10",
                rezultat.getLocatie()
        );
    }

    @Test
    void actualizeazaCabinet() {
        Cabinet cabinet = creeazaCabinet();

        repository.saveAndFlush(cabinet);
        entityManager.clear();

        Cabinet cabinetSalvat = repository
                .findById(cabinet.getIdCabinet())
                .orElseThrow();

        cabinetSalvat.actualizeazaInformatii(
                "Cabinet Neurologie",
                "Etajul 2, camera 15"
        );

        repository.saveAndFlush(cabinetSalvat);
        entityManager.clear();

        Cabinet rezultat = repository
                .findById(cabinet.getIdCabinet())
                .orElseThrow();

        assertEquals(
                "Cabinet Neurologie",
                rezultat.getDenumire()
        );

        assertEquals(
                "Etajul 2, camera 15",
                rezultat.getLocatie()
        );
    }

    @Test
    void listeazaCabinete() {
        Cabinet cabinet1 = creeazaCabinet();

        Cabinet cabinet2 = new Cabinet(
                generatorId.urmatorulId(),
                "Cabinet Dermatologie",
                "Parter, camera 3"
        );

        repository.saveAndFlush(cabinet1);
        repository.saveAndFlush(cabinet2);

        entityManager.clear();

        var cabinete = repository.findAll();

        assertTrue(
                cabinete.stream().anyMatch(c ->
                        c.getIdCabinet().equals(
                                cabinet1.getIdCabinet()
                        )
                )
        );

        assertTrue(
                cabinete.stream().anyMatch(c ->
                        c.getIdCabinet().equals(
                                cabinet2.getIdCabinet()
                        )
                )
        );
    }

    @Test
    void cautaCabinetInexistent() {
        Long idInexistent = generatorId.urmatorulId();

        assertTrue(
                repository.findById(idInexistent).isEmpty()
        );
    }

    @Test
    void stergeCabinet() {
        Cabinet cabinet = creeazaCabinet();

        repository.saveAndFlush(cabinet);
        entityManager.clear();

        repository.deleteById(cabinet.getIdCabinet());
        repository.flush();

        entityManager.clear();

        assertTrue(
                repository.findById(
                        cabinet.getIdCabinet()
                ).isEmpty()
        );
    }
}