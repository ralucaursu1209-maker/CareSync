package ro.caresync.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import ro.caresync.domain.Administrator;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Cabinet;
import ro.caresync.dto.CabinetDTO;
import ro.caresync.persistence.CabinetJpaRepository;
import ro.caresync.persistence.UtilizatorJpaRepository;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestCabinetRestController {

    @LocalServerPort
    private int port;

    @Autowired
    private CabinetJpaRepository cabinetRepository;

    @Autowired
    private UtilizatorJpaRepository utilizatorRepository;

    @Autowired
    private IParolaService parolaService;

    @Autowired
    private GeneratorId generatorId;

    private RestTemplate restTemplate;

    private String baseUrl;

    private Cabinet cabinet;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate();

        baseUrl = "http://localhost:" + port
                + "/caresync/api/cabinete";

        cabinet = cabinetRepository.saveAndFlush(
                new Cabinet(
                        generatorId.urmatorulId(),
                        "Cabinet cardiologie",
                        "Etajul 1"
                )
        );
    }

    // Testarea listarii cabinetelor
    @Test
    void testListareCabinete() {

        ResponseEntity<CabinetDTO[]> raspuns =
                restTemplate.getForEntity(
                        baseUrl,
                        CabinetDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertTrue(
                Arrays.stream(raspuns.getBody())
                        .anyMatch(dto ->
                                cabinet.getIdCabinet()
                                        .equals(dto.idCabinet()))
        );
    }

    // Testarea cautarii unui cabinet existent
    @Test
    void testCautareCabinetDupaId() {

        ResponseEntity<CabinetDTO> raspuns =
                restTemplate.getForEntity(
                        baseUrl + "/" + cabinet.getIdCabinet(),
                        CabinetDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        CabinetDTO dto = raspuns.getBody();

        assertNotNull(dto);

        assertEquals(cabinet.getIdCabinet(), dto.idCabinet());

        assertEquals("Cabinet cardiologie", dto.denumire());

        assertEquals("Etajul 1", dto.locatie());
    }

    // Testarea cautarii unui cabinet inexistent
    @Test
    void testCabinetInexistent() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.getForEntity(
                        baseUrl + "/-1",
                        CabinetDTO.class
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exceptie.getStatusCode()
        );
    }

    // Testarea adaugarii fara autentificare
    @Test
    void testAdaugareCabinetFaraToken() {

        CabinetDTO cerere = new CabinetDTO(
                null,
                "Cabinet neurologie",
                "Etajul 2"
        );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        CabinetDTO.class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea adaugarii autorizate a unui cabinet
    @Test
    void testAdaugareCabinet() {

        String token = autentificaAdministrator();

        CabinetDTO dto = new CabinetDTO(
                null,
                "Cabinet neurologie",
                "Etajul 2"
        );

        HttpEntity<CabinetDTO> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<CabinetDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        CabinetDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        CabinetDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertNotNull(rezultat.idCabinet());

        assertEquals("Cabinet neurologie", rezultat.denumire());

        assertEquals("Etajul 2", rezultat.locatie());

        Cabinet cabinetSalvat = cabinetRepository
                .findById(rezultat.idCabinet())
                .orElseThrow();

        assertEquals(
                "Cabinet neurologie",
                cabinetSalvat.getDenumire()
        );

        assertEquals(
                "Etajul 2",
                cabinetSalvat.getLocatie()
        );
    }

    // Testarea modificarii autorizate a unui cabinet
    @Test
    void testModificareCabinet() {

        String token = autentificaAdministrator();

        CabinetDTO dto = new CabinetDTO(
                cabinet.getIdCabinet(),
                "Cabinet cardiologie actualizat",
                "Etajul 3"
        );

        HttpEntity<CabinetDTO> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<CabinetDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + cabinet.getIdCabinet(),
                        HttpMethod.PUT,
                        cerere,
                        CabinetDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        CabinetDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertEquals(
                cabinet.getIdCabinet(),
                rezultat.idCabinet()
        );

        assertEquals(
                "Cabinet cardiologie actualizat",
                rezultat.denumire()
        );

        assertEquals("Etajul 3", rezultat.locatie());

        Cabinet cabinetModificat = cabinetRepository
                .findById(cabinet.getIdCabinet())
                .orElseThrow();

        assertEquals(
                "Cabinet cardiologie actualizat",
                cabinetModificat.getDenumire()
        );

        assertEquals(
                "Etajul 3",
                cabinetModificat.getLocatie()
        );
    }

    // Testarea adaugarii unui cabinet cu date invalide
    @Test
    void testAdaugareCabinetDateInvalide() {

        String token = autentificaAdministrator();

        CabinetDTO dto = new CabinetDTO(
                null,
                "",
                ""
        );

        HttpEntity<CabinetDTO> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        CabinetDTO.class
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exceptie.getStatusCode()
        );
    }

    // Testarea modificarii fara autentificare
    @Test
    void testModificareCabinetFaraToken() {

        CabinetDTO dto = new CabinetDTO(
                cabinet.getIdCabinet(),
                "Cabinet modificat",
                "Etajul 4"
        );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/" + cabinet.getIdCabinet(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        CabinetDTO.class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );

        Cabinet cabinetNemodificat = cabinetRepository
                .findById(cabinet.getIdCabinet())
                .orElseThrow();

        assertEquals(
                "Cabinet cardiologie",
                cabinetNemodificat.getDenumire()
        );

        assertEquals(
                "Etajul 1",
                cabinetNemodificat.getLocatie()
        );
    }

    // Crearea si autentificarea unui administrator de test
    private String autentificaAdministrator() {

        Long id = generatorId.urmatorulId();

        String email = "admincabinet" + id + "@test.ro";

        Administrator administrator = new Administrator(
                id,
                "Administrator",
                "Test",
                new AdresaEmail(email),
                parolaService.genereazaHash(PAROLA)
        );

        utilizatorRepository.saveAndFlush(administrator);

        CerereAutentificare cerere =
                new CerereAutentificare(email, PAROLA);

        ResponseEntity<RaspunsAutentificare> raspuns =
                restTemplate.postForEntity(
                        "http://localhost:" + port
                                + "/caresync/api/autentificare/login",
                        cerere,
                        RaspunsAutentificare.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertNotNull(raspuns.getBody().token());

        assertFalse(raspuns.getBody().token().isBlank());

        return raspuns.getBody().token();
    }

    // Construirea headerelor HTTP
    private HttpHeaders creeazaHeadere(String token) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        headers.set("X-Auth-Token", token);

        return headers;
    }
}