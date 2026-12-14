package ro.caresync.persistence;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ro.caresync.domain.*;
import ro.caresync.services.GeneratorId;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class TestUtilizatorJpaRepository {

    @Autowired
    private UtilizatorJpaRepository repository;

    @Autowired
    private GeneratorId generatorId;

    @Autowired
    private EntityManager entityManager;

    private Pacient creeazaPacient() {
        Long id = generatorId.urmatorulId();

        return new Pacient(
                id,
                "Popescu",
                "Maria",
                new AdresaEmail("pacient" + id + "@test.ro"),
                "hash-test",
                "0712345678"
        );
    }

    @Test
    void salveazaSiCitestePacient() {
        Pacient pacient = creeazaPacient();

        repository.saveAndFlush(pacient);
        entityManager.clear();

        Utilizator rezultat = repository
                .findById(pacient.getIdUtilizator())
                .orElseThrow();

        Pacient pacientSalvat = assertInstanceOf(
                Pacient.class,
                rezultat
        );

        assertEquals("Popescu", pacientSalvat.getNume());
        assertEquals("Maria", pacientSalvat.getPrenume());
        assertEquals("0712345678", pacientSalvat.getTelefon());
        assertEquals(pacient.getEmail(), pacientSalvat.getEmail());
        assertTrue(pacientSalvat.isActiv());
    }

    @Test
    void salveazaSiCitesteMedic() {
        Long id = generatorId.urmatorulId();

        Medic medic = new Medic(
                id,
                "Ionescu",
                "Andrei",
                new AdresaEmail("medic" + id + "@test.ro"),
                "hash-test",
                "Cardiologie"
        );

        repository.saveAndFlush(medic);
        entityManager.clear();

        Utilizator rezultat = repository.findById(id)
                .orElseThrow();

        Medic medicSalvat = assertInstanceOf(
                Medic.class,
                rezultat
        );

        assertEquals(
                "Cardiologie",
                medicSalvat.getSpecializare()
        );
    }

    @Test
    void salveazaSiCitesteAdministrator() {
        Long id = generatorId.urmatorulId();

        Administrator administrator = new Administrator(
                id,
                "Dumitrescu",
                "Ana",
                new AdresaEmail("admin" + id + "@test.ro"),
                "hash-test"
        );

        repository.saveAndFlush(administrator);
        entityManager.clear();

        Utilizator rezultat = repository.findById(id)
                .orElseThrow();

        assertInstanceOf(Administrator.class, rezultat);
        assertTrue(rezultat.isActiv());
    }

    @Test
    void cautaUtilizatorDupaEmail() {
        Pacient pacient = creeazaPacient();

        repository.saveAndFlush(pacient);
        entityManager.clear();

        Utilizator rezultat = repository.cautaDupaEmail(
                pacient.getEmail().valoare()
        ).orElseThrow();

        assertEquals(
                pacient.getIdUtilizator(),
                rezultat.getIdUtilizator()
        );
    }

    @Test
    void cautaEmailFaraDiferentiereMajuscule() {
        Pacient pacient = creeazaPacient();

        repository.saveAndFlush(pacient);
        entityManager.clear();

        Utilizator rezultat = repository.cautaDupaEmail(
                pacient.getEmail().valoare()
                        .toUpperCase(java.util.Locale.ROOT)
        ).orElseThrow();

        assertEquals(
                pacient.getIdUtilizator(),
                rezultat.getIdUtilizator()
        );
    }

    @Test
    void verificaEmailFolositDeAltUtilizator() {
        Pacient pacient = creeazaPacient();

        repository.saveAndFlush(pacient);
        entityManager.clear();

        Long altId = generatorId.urmatorulId();

        assertTrue(
                repository.existaEmailLaAltUtilizator(
                        pacient.getEmail().valoare(),
                        altId
                )
        );

        assertFalse(
                repository.existaEmailLaAltUtilizator(
                        pacient.getEmail().valoare(),
                        pacient.getIdUtilizator()
                )
        );
    }

    @Test
    void actualizeazaPacient() {
        Pacient pacient = creeazaPacient();

        repository.saveAndFlush(pacient);
        entityManager.clear();

        Pacient pacientSalvat = assertInstanceOf(
                Pacient.class,
                repository.findById(
                        pacient.getIdUtilizator()
                ).orElseThrow()
        );

        pacientSalvat.actualizeazaTelefon("0799999999");

        repository.saveAndFlush(pacientSalvat);
        entityManager.clear();

        Pacient rezultat = assertInstanceOf(
                Pacient.class,
                repository.findById(
                        pacient.getIdUtilizator()
                ).orElseThrow()
        );

        assertEquals("0799999999", rezultat.getTelefon());
    }

    @Test
    void dezactiveazaUtilizator() {
        Pacient pacient = creeazaPacient();

        repository.saveAndFlush(pacient);
        entityManager.clear();

        Utilizator utilizator = repository.findById(
                pacient.getIdUtilizator()
        ).orElseThrow();

        utilizator.dezactiveaza();

        repository.saveAndFlush(utilizator);
        entityManager.clear();

        Utilizator rezultat = repository.findById(
                pacient.getIdUtilizator()
        ).orElseThrow();

        assertFalse(rezultat.isActiv());
    }

    @Test
    void stergeUtilizator() {
        Pacient pacient = creeazaPacient();

        repository.saveAndFlush(pacient);
        entityManager.clear();

        repository.deleteById(pacient.getIdUtilizator());
        repository.flush();

        entityManager.clear();

        assertTrue(
                repository.findById(
                        pacient.getIdUtilizator()
                ).isEmpty()
        );
    }
}