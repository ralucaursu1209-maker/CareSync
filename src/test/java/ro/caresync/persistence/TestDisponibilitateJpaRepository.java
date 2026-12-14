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

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class TestDisponibilitateJpaRepository {

    @Autowired
    private ProgramLucruMedicJpaRepository programRepository;

    @Autowired
    private PerioadaIndisponibilitateJpaRepository
            indisponibilitateRepository;

    @Autowired
    private UtilizatorJpaRepository utilizatorRepository;

    @Autowired
    private CabinetJpaRepository cabinetRepository;

    @Autowired
    private GeneratorId generatorId;

    @Autowired
    private EntityManager entityManager;

    private Medic medic;
    private Cabinet cabinet;

    private LocalDateTime inceput;
    private LocalDateTime sfarsit;

    @BeforeEach
    void initializare() {

        inceput = LocalDateTime.of(2030, 5, 10, 8, 0);
        sfarsit = inceput.plusHours(8);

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

        utilizatorRepository.saveAndFlush(medic);
        cabinetRepository.saveAndFlush(cabinet);

        entityManager.clear();
    }

    private ProgramLucruMedic creeazaProgramLucru() {

        return new ProgramLucruMedic(
                generatorId.urmatorulId(),
                medic.getIdUtilizator(),
                cabinet.getIdCabinet(),
                new IntervalOrar(inceput, sfarsit)
        );
    }

    private PerioadaIndisponibilitate
    creeazaIndisponibilitateMedic() {

        return new PerioadaIndisponibilitate(
                generatorId.urmatorulId(),
                medic.getIdUtilizator(),
                null,
                new IntervalOrar(
                        inceput.plusHours(1),
                        inceput.plusHours(2)
                ),
                "Concediu"
        );
    }

    private PerioadaIndisponibilitate
    creeazaIndisponibilitateCabinet() {

        return new PerioadaIndisponibilitate(
                generatorId.urmatorulId(),
                null,
                cabinet.getIdCabinet(),
                new IntervalOrar(
                        inceput.plusHours(3),
                        inceput.plusHours(4)
                ),
                "Mentenanta cabinet"
        );
    }

    @Test
    void salveazaSiCitesteProgramLucru() {

        ProgramLucruMedic program = creeazaProgramLucru();

        programRepository.saveAndFlush(program);
        entityManager.clear();

        ProgramLucruMedic rezultat = programRepository
                .findById(program.getIdProgramLucru())
                .orElseThrow();

        assertEquals(
                program.getIdProgramLucru(),
                rezultat.getIdProgramLucru()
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
                inceput,
                rezultat.getInterval().inceput()
        );

        assertEquals(
                sfarsit,
                rezultat.getInterval().sfarsit()
        );
    }

    @Test
    void cautaProgramLucruDupaMedic() {

        ProgramLucruMedic program = creeazaProgramLucru();

        programRepository.saveAndFlush(program);
        entityManager.clear();

        var programe = programRepository.findByIdMedic(
                medic.getIdUtilizator()
        );

        assertEquals(1, programe.size());

        assertEquals(
                program.getIdProgramLucru(),
                programe.getFirst().getIdProgramLucru()
        );
    }

    @Test
    void actualizeazaProgramLucru() {

        ProgramLucruMedic program = creeazaProgramLucru();

        programRepository.saveAndFlush(program);
        entityManager.clear();

        ProgramLucruMedic programSalvat = programRepository
                .findById(program.getIdProgramLucru())
                .orElseThrow();

        IntervalOrar intervalNou = new IntervalOrar(
                inceput.plusHours(1),
                sfarsit.plusHours(1)
        );

        programSalvat.actualizeaza(
                cabinet.getIdCabinet(),
                intervalNou
        );

        programRepository.saveAndFlush(programSalvat);
        entityManager.clear();

        ProgramLucruMedic rezultat = programRepository
                .findById(program.getIdProgramLucru())
                .orElseThrow();

        assertEquals(
                intervalNou,
                rezultat.getInterval()
        );
    }

    @Test
    void stergeProgramLucru() {

        ProgramLucruMedic program = creeazaProgramLucru();

        programRepository.saveAndFlush(program);
        entityManager.clear();

        programRepository.deleteById(
                program.getIdProgramLucru()
        );

        programRepository.flush();
        entityManager.clear();

        assertTrue(
                programRepository.findById(
                        program.getIdProgramLucru()
                ).isEmpty()
        );
    }

    @Test
    void salveazaIndisponibilitateMedic() {

        PerioadaIndisponibilitate indisponibilitate =
                creeazaIndisponibilitateMedic();

        indisponibilitateRepository.saveAndFlush(
                indisponibilitate
        );

        entityManager.clear();

        PerioadaIndisponibilitate rezultat =
                indisponibilitateRepository.findById(
                        indisponibilitate.getIdIndisponibilitate()
                ).orElseThrow();

        assertEquals(
                medic.getIdUtilizator(),
                rezultat.getIdMedic()
        );

        assertNull(rezultat.getIdCabinet());

        assertEquals(
                "Concediu",
                rezultat.getMotiv()
        );

        assertEquals(
                indisponibilitate.getInterval(),
                rezultat.getInterval()
        );
    }

    @Test
    void salveazaIndisponibilitateCabinet() {

        PerioadaIndisponibilitate indisponibilitate =
                creeazaIndisponibilitateCabinet();

        indisponibilitateRepository.saveAndFlush(
                indisponibilitate
        );

        entityManager.clear();

        PerioadaIndisponibilitate rezultat =
                indisponibilitateRepository.findById(
                        indisponibilitate.getIdIndisponibilitate()
                ).orElseThrow();

        assertNull(rezultat.getIdMedic());

        assertEquals(
                cabinet.getIdCabinet(),
                rezultat.getIdCabinet()
        );

        assertEquals(
                "Mentenanta cabinet",
                rezultat.getMotiv()
        );

        assertEquals(
                indisponibilitate.getInterval(),
                rezultat.getInterval()
        );
    }

    @Test
    void cautaIndisponibilitatiDupaMedic() {

        PerioadaIndisponibilitate indisponibilitate =
                creeazaIndisponibilitateMedic();

        indisponibilitateRepository.saveAndFlush(
                indisponibilitate
        );

        entityManager.clear();

        var indisponibilitati =
                indisponibilitateRepository.findByIdMedic(
                        medic.getIdUtilizator()
                );

        assertEquals(1, indisponibilitati.size());

        assertEquals(
                indisponibilitate.getIdIndisponibilitate(),
                indisponibilitati.getFirst()
                        .getIdIndisponibilitate()
        );
    }

    @Test
    void cautaIndisponibilitatiDupaCabinet() {

        PerioadaIndisponibilitate indisponibilitate =
                creeazaIndisponibilitateCabinet();

        indisponibilitateRepository.saveAndFlush(
                indisponibilitate
        );

        entityManager.clear();

        var indisponibilitati =
                indisponibilitateRepository.findByIdCabinet(
                        cabinet.getIdCabinet()
                );

        assertEquals(1, indisponibilitati.size());

        assertEquals(
                indisponibilitate.getIdIndisponibilitate(),
                indisponibilitati.getFirst()
                        .getIdIndisponibilitate()
        );
    }

    @Test
    void actualizeazaIndisponibilitate() {

        PerioadaIndisponibilitate indisponibilitate =
                creeazaIndisponibilitateMedic();

        indisponibilitateRepository.saveAndFlush(
                indisponibilitate
        );

        entityManager.clear();

        PerioadaIndisponibilitate indisponibilitateSalvata =
                indisponibilitateRepository.findById(
                        indisponibilitate.getIdIndisponibilitate()
                ).orElseThrow();

        IntervalOrar intervalNou = new IntervalOrar(
                inceput.plusHours(2),
                inceput.plusHours(5)
        );

        indisponibilitateSalvata.actualizeaza(
                intervalNou,
                "Concediu prelungit"
        );

        indisponibilitateRepository.saveAndFlush(
                indisponibilitateSalvata
        );

        entityManager.clear();

        PerioadaIndisponibilitate rezultat =
                indisponibilitateRepository.findById(
                        indisponibilitate.getIdIndisponibilitate()
                ).orElseThrow();

        assertEquals(
                intervalNou,
                rezultat.getInterval()
        );

        assertEquals(
                "Concediu prelungit",
                rezultat.getMotiv()
        );
    }

    @Test
    void stergeIndisponibilitate() {

        PerioadaIndisponibilitate indisponibilitate =
                creeazaIndisponibilitateMedic();

        indisponibilitateRepository.saveAndFlush(
                indisponibilitate
        );

        entityManager.clear();

        indisponibilitateRepository.deleteById(
                indisponibilitate.getIdIndisponibilitate()
        );

        indisponibilitateRepository.flush();
        entityManager.clear();

        assertTrue(
                indisponibilitateRepository.findById(
                        indisponibilitate.getIdIndisponibilitate()
                ).isEmpty()
        );
    }
}