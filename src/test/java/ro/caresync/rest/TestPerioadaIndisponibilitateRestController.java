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
import ro.caresync.dto.PerioadaIndisponibilitateDTO;
import ro.caresync.persistence.*;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;
import ro.caresync.rest.PerioadaIndisponibilitateRestController.CerereIndisponibilitate;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestPerioadaIndisponibilitateRestController {

    @LocalServerPort
    private int port;

    @Autowired
    private UtilizatorJpaRepository utilizatorRepository;

    @Autowired
    private PerioadaIndisponibilitateJpaRepository indisponibilitateRepository;

    @Autowired
    private IParolaService parolaService;

    @Autowired
    private GeneratorId generatorId;

    private RestTemplate restTemplate;

    private String baseUrl;

    private Administrator administrator;

    private Medic medic;

    private PerioadaIndisponibilitate indisponibilitate;

    private LocalDateTime inceput;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate();

        baseUrl = "http://localhost:" + port
                + "/caresync/api/indisponibilitati";

        Long idAdministrator = generatorId.urmatorulId();

        administrator = utilizatorRepository.saveAndFlush(
                new Administrator(
                        idAdministrator,
                        "Administrator",
                        "Test",
                        new AdresaEmail(
                                "adminindisponibilitate"
                                        + idAdministrator + "@test.ro"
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
                                "medicindisponibilitate"
                                        + idMedic + "@test.ro"
                        ),
                        parolaService.genereazaHash(PAROLA),
                        "Cardiologie"
                )
        );

        inceput = LocalDateTime.now()
                .plusDays(2)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        indisponibilitate =
                indisponibilitateRepository.saveAndFlush(
                        new PerioadaIndisponibilitate(
                                generatorId.urmatorulId(),
                                medic.getIdUtilizator(),
                                null,
                                new IntervalOrar(
                                        inceput,
                                        inceput.plusHours(2)
                                ),
                                "Concediu"
                        )
                );
    }

    // Testarea listarii perioadelor de indisponibilitate
    @Test
    void testListareIndisponibilitati() {

        String token = autentificaAdministrator();

        ResponseEntity<PerioadaIndisponibilitateDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        PerioadaIndisponibilitateDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertTrue(
                Arrays.stream(raspuns.getBody())
                        .anyMatch(dto ->
                                indisponibilitate.getIdIndisponibilitate()
                                        .equals(dto.idIndisponibilitate()))
        );
    }

    // Testarea adaugarii unei perioade de indisponibilitate
    @Test
    void testAdaugareIndisponibilitate() {

        String token = autentificaAdministrator();

        LocalDateTime inceputNou = inceput.plusDays(1);

        CerereIndisponibilitate dto =
                new CerereIndisponibilitate(
                        inceputNou,
                        inceputNou.plusHours(3),
                        "Conferinta medicala"
                );

        ResponseEntity<PerioadaIndisponibilitateDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl + "/medic/" + medic.getIdUtilizator(),
                        new HttpEntity<>(dto, creeazaHeadere(token)),
                        PerioadaIndisponibilitateDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        PerioadaIndisponibilitateDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertNotNull(rezultat.idIndisponibilitate());

        assertEquals(
                medic.getIdUtilizator(),
                rezultat.idMedic()
        );

        assertNull(rezultat.idCabinet());

        assertEquals(inceputNou, rezultat.inceput());

        assertEquals(
                inceputNou.plusHours(3),
                rezultat.sfarsit()
        );

        assertEquals("Conferinta medicala", rezultat.motiv());

        assertTrue(
                indisponibilitateRepository
                        .findById(rezultat.idIndisponibilitate())
                        .isPresent()
        );
    }

    // Testarea eliminarii unei perioade de indisponibilitate
    @Test
    void testEliminareIndisponibilitate() {

        String token = autentificaAdministrator();

        Long id = indisponibilitate.getIdIndisponibilitate();

        ResponseEntity<Void> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + id,
                        HttpMethod.DELETE,
                        new HttpEntity<>(creeazaHeadere(token)),
                        Void.class
                );

        assertEquals(
                HttpStatus.NO_CONTENT,
                raspuns.getStatusCode()
        );

        assertFalse(
                indisponibilitateRepository.existsById(id)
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