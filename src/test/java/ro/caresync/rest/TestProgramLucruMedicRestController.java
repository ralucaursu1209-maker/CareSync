package ro.caresync.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestTemplate;

import ro.caresync.domain.*;
import ro.caresync.dto.ProgramLucruMedicDTO;
import ro.caresync.persistence.*;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;
import ro.caresync.rest.ProgramLucruMedicRestController.CerereCreareProgramLucru;
import ro.caresync.rest.ProgramLucruMedicRestController.CerereModificareProgramLucru;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestProgramLucruMedicRestController {

    @LocalServerPort
    private int port;

    @Autowired
    private UtilizatorJpaRepository utilizatorRepository;

    @Autowired
    private CabinetJpaRepository cabinetRepository;

    @Autowired
    private ProgramLucruMedicJpaRepository programLucruRepository;

    @Autowired
    private IParolaService parolaService;

    @Autowired
    private GeneratorId generatorId;

    private RestTemplate restTemplate;

    private String baseUrl;

    private Administrator administrator;

    private Medic medic;

    private Cabinet cabinet;

    private ProgramLucruMedic programLucru;

    private LocalDateTime inceput;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate();

        baseUrl = "http://localhost:" + port
                + "/caresync/api/programe-lucru";

        Long idAdministrator = generatorId.urmatorulId();

        administrator = utilizatorRepository.saveAndFlush(
                new Administrator(
                        idAdministrator,
                        "Administrator",
                        "Test",
                        new AdresaEmail(
                                "adminprogram" + idAdministrator + "@test.ro"
                        ),
                        parolaService.genereazaHash(PAROLA)
                )
        );

        Long idMedic = generatorId.urmatorulId();

        medic = utilizatorRepository.saveAndFlush(
                new Medic(
                        idMedic,
                        "Popescu",
                        "Andrei",
                        new AdresaEmail(
                                "medicprogram" + idMedic + "@test.ro"
                        ),
                        parolaService.genereazaHash(PAROLA),
                        "Cardiologie"
                )
        );

        cabinet = cabinetRepository.saveAndFlush(
                new Cabinet(
                        generatorId.urmatorulId(),
                        "Cabinet cardiologie",
                        "Etajul 1"
                )
        );

        inceput = LocalDateTime.now()
                .plusDays(2)
                .withHour(8)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        programLucru = programLucruRepository.saveAndFlush(
                new ProgramLucruMedic(
                        generatorId.urmatorulId(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        new IntervalOrar(
                                inceput,
                                inceput.plusHours(4)
                        )
                )
        );
    }

    // Testarea listarii programelor de lucru
    @Test
    void testListareProgrameLucru() {

        String token = autentificaAdministrator();

        ResponseEntity<ProgramLucruMedicDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ProgramLucruMedicDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertTrue(
                Arrays.stream(raspuns.getBody())
                        .anyMatch(dto ->
                                programLucru.getIdProgramLucru()
                                        .equals(dto.idProgramLucru()))
        );
    }

    // Testarea adaugarii unui program de lucru
    @Test
    void testAdaugareProgramLucru() {

        String token = autentificaAdministrator();

        LocalDateTime inceputNou = inceput.plusDays(1);

        CerereCreareProgramLucru dto =
                new CerereCreareProgramLucru(
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        inceputNou,
                        inceputNou.plusHours(6)
                );

        ResponseEntity<ProgramLucruMedicDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl,
                        new HttpEntity<>(dto, creeazaHeadere(token)),
                        ProgramLucruMedicDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        ProgramLucruMedicDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertNotNull(rezultat.idProgramLucru());

        assertEquals(
                medic.getIdUtilizator(),
                rezultat.idMedic()
        );

        assertEquals(
                cabinet.getIdCabinet(),
                rezultat.idCabinet()
        );

        assertEquals(inceputNou, rezultat.inceput());

        assertEquals(
                inceputNou.plusHours(6),
                rezultat.sfarsit()
        );

        assertTrue(
                programLucruRepository
                        .findById(rezultat.idProgramLucru())
                        .isPresent()
        );
    }

    // Testarea modificarii unui program de lucru
    @Test
    void testModificareProgramLucru() {

        String token = autentificaAdministrator();

        LocalDateTime inceputNou = inceput.plusHours(1);

        CerereModificareProgramLucru dto =
                new CerereModificareProgramLucru(
                        cabinet.getIdCabinet(),
                        inceputNou,
                        inceputNou.plusHours(5)
                );

        ResponseEntity<ProgramLucruMedicDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + programLucru.getIdProgramLucru(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto, creeazaHeadere(token)),
                        ProgramLucruMedicDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        ProgramLucruMedicDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertEquals(
                programLucru.getIdProgramLucru(),
                rezultat.idProgramLucru()
        );

        assertEquals(inceputNou, rezultat.inceput());

        assertEquals(
                inceputNou.plusHours(5),
                rezultat.sfarsit()
        );

        ProgramLucruMedic programModificat =
                programLucruRepository
                        .findById(programLucru.getIdProgramLucru())
                        .orElseThrow();

        assertEquals(
                inceputNou,
                programModificat.getInterval().inceput()
        );
    }

    private String autentificaAdministrator() {

        ResponseEntity<RaspunsAutentificare> raspuns =
                restTemplate.postForEntity(
                        "http://localhost:" + port
                                + "/caresync/api/autentificare/login",
                        new CerereAutentificare(
                                administrator.getEmail().valoare(),
                                PAROLA
                        ),
                        RaspunsAutentificare.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertNotNull(raspuns.getBody().token());

        return raspuns.getBody().token();
    }

    private HttpHeaders creeazaHeadere(String token) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        headers.set("X-Auth-Token", token);

        return headers;
    }
}