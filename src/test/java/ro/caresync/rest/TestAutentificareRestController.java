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
import ro.caresync.persistence.UtilizatorJpaRepository;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsSesiune;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestAutentificareRestController {

    @LocalServerPort
    private int port;

    @Autowired
    private UtilizatorJpaRepository utilizatorRepository;

    @Autowired
    private IParolaService parolaService;

    @Autowired
    private GeneratorId generatorId;

    private RestTemplate restTemplate;

    private String baseUrl;

    private Administrator administrator;

    private String email;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate();

        baseUrl = "http://localhost:" + port
                + "/caresync/api/autentificare";

        Long id = generatorId.urmatorulId();

        email = "administrator" + id + "@test.ro";

        administrator = utilizatorRepository.saveAndFlush(
                new Administrator(
                        id,
                        "Administrator",
                        "Test",
                        new AdresaEmail(email),
                        parolaService.genereazaHash(PAROLA)
                )
        );
    }

    // Testarea autentificarii cu date corecte
    @Test
    void testAutentificareReusita() {

        CerereAutentificare cerere =
                new CerereAutentificare(email, PAROLA);

        ResponseEntity<RaspunsAutentificare> raspuns =
                restTemplate.postForEntity(
                        baseUrl + "/login",
                        cerere,
                        RaspunsAutentificare.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertNotNull(raspuns.getBody().token());

        assertFalse(raspuns.getBody().token().isBlank());
    }

    // Testarea autentificarii cu parola gresita
    @Test
    void testAutentificareParolaGresita() {

        CerereAutentificare cerere =
                new CerereAutentificare(
                        email,
                        "ParolaGresita"
                );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl + "/login",
                        cerere,
                        RaspunsAutentificare.class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea identificarii utilizatorului autentificat
    @Test
    void testVizualizareSesiune() {

        String token = autentifica();

        HttpEntity<Void> cerere =
                new HttpEntity<>(creeazaHeadere(token));

        ResponseEntity<RaspunsSesiune> raspuns =
                restTemplate.exchange(
                        baseUrl + "/sesiune",
                        HttpMethod.GET,
                        cerere,
                        RaspunsSesiune.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertEquals(
                administrator.getIdUtilizator(),
                raspuns.getBody().idUtilizator()
        );
    }

    // Testarea accesului cu un token invalid
    @Test
    void testSesiuneTokenInvalid() {

        HttpEntity<Void> cerere =
                new HttpEntity<>(
                        creeazaHeadere("token-invalid")
                );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/sesiune",
                        HttpMethod.GET,
                        cerere,
                        RaspunsSesiune.class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea accesului fara token
    @Test
    void testSesiuneFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.getForEntity(
                        baseUrl + "/sesiune",
                        RaspunsSesiune.class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea deconectarii si invalidarii tokenului
    @Test
    void testDeconectare() {

        String token = autentifica();

        HttpEntity<Void> cerere =
                new HttpEntity<>(creeazaHeadere(token));

        ResponseEntity<Void> raspuns =
                restTemplate.exchange(
                        baseUrl + "/logout",
                        HttpMethod.POST,
                        cerere,
                        Void.class
                );

        assertEquals(
                HttpStatus.NO_CONTENT,
                raspuns.getStatusCode()
        );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/sesiune",
                        HttpMethod.GET,
                        cerere,
                        RaspunsSesiune.class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea validarii datelor de autentificare
    @Test
    void testAutentificareDateInvalide() {

        CerereAutentificare cerere =
                new CerereAutentificare(
                        "email-invalid",
                        ""
                );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl + "/login",
                        cerere,
                        RaspunsAutentificare.class
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exceptie.getStatusCode()
        );
    }

    // Metoda auxiliara pentru obtinerea tokenului
    private String autentifica() {

        CerereAutentificare cerere =
                new CerereAutentificare(email, PAROLA);

        ResponseEntity<RaspunsAutentificare> raspuns =
                restTemplate.postForEntity(
                        baseUrl + "/login",
                        cerere,
                        RaspunsAutentificare.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertNotNull(raspuns.getBody().token());

        assertFalse(raspuns.getBody().token().isBlank());

        return raspuns.getBody().token();
    }

    // Metoda auxiliara pentru transmiterea tokenului
    private HttpHeaders creeazaHeadere(String token) {

        HttpHeaders headers = new HttpHeaders();

        headers.set("X-Auth-Token", token);

        return headers;
    }
}