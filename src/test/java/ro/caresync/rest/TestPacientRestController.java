package ro.caresync.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import ro.caresync.domain.Administrator;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Pacient;
import ro.caresync.dto.PacientDTO;
import ro.caresync.persistence.UtilizatorJpaRepository;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;
import ro.caresync.rest.PacientRestController.CerereCrearePacient;
import ro.caresync.rest.PacientRestController.CerereModificarePacient;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestPacientRestController {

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

    private Pacient pacient;

    private String emailPacient;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate(
                new JdkClientHttpRequestFactory()
        );

        baseUrl = "http://localhost:" + port
                + "/caresync/api/pacienti";

        Long id = generatorId.urmatorulId();

        emailPacient = "pacient" + id + "@test.ro";

        pacient = utilizatorRepository.saveAndFlush(
                new Pacient(
                        id,
                        "Popescu",
                        "Maria",
                        new AdresaEmail(emailPacient),
                        parolaService.genereazaHash(PAROLA),
                        "0712345678"
                )
        );
    }

    // Testarea listarii pacientilor
    @Test
    void testListarePacienti() {

        String token = autentificaAdministrator();

        ResponseEntity<PacientDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        PacientDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertTrue(
                Arrays.stream(raspuns.getBody())
                        .anyMatch(dto ->
                                pacient.getIdUtilizator()
                                        .equals(dto.idUtilizator()))
        );
    }

    // Testarea cautarii unui pacient dupa ID
    @Test
    void testCautarePacientDupaId() {

        String token = autentificaAdministrator();

        ResponseEntity<PacientDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + pacient.getIdUtilizator(),
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        PacientDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        PacientDTO dto = raspuns.getBody();

        assertNotNull(dto);

        assertEquals(
                pacient.getIdUtilizator(),
                dto.idUtilizator()
        );

        assertEquals("Popescu", dto.nume());

        assertEquals("Maria", dto.prenume());

        assertEquals(emailPacient, dto.email());

        assertEquals("0712345678", dto.telefon());

        assertTrue(dto.activ());
    }

    // Testarea cautarii unui pacient inexistent
    @Test
    void testPacientInexistent() {

        String token = autentificaAdministrator();

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/-1",
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        PacientDTO.class
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exceptie.getStatusCode()
        );
    }

    // Testarea crearii unui pacient
    @Test
    void testCrearePacient() {

        String token = autentificaAdministrator();

        String emailNou = "pacientnou"
                + generatorId.urmatorulId()
                + "@test.ro";

        CerereCrearePacient dto = new CerereCrearePacient(
                "Ionescu",
                "Andrei",
                emailNou,
                PAROLA,
                "0723456789"
        );

        HttpEntity<CerereCrearePacient> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<PacientDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        PacientDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        PacientDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertNotNull(rezultat.idUtilizator());

        assertEquals("Ionescu", rezultat.nume());

        assertEquals("Andrei", rezultat.prenume());

        assertEquals(emailNou, rezultat.email());

        assertEquals("0723456789", rezultat.telefon());

        assertTrue(rezultat.activ());

        Pacient pacientSalvat = assertInstanceOf(
                Pacient.class,
                utilizatorRepository
                        .findById(rezultat.idUtilizator())
                        .orElseThrow()
        );

        assertEquals(
                "0723456789",
                pacientSalvat.getTelefon()
        );

        assertTrue(pacientSalvat.isActiv());
    }

    // Testarea modificarii unui pacient
    @Test
    void testModificarePacient() {

        String token = autentificaAdministrator();

        String emailNou = "pacientmodificat"
                + generatorId.urmatorulId()
                + "@test.ro";

        CerereModificarePacient dto =
                new CerereModificarePacient(
                        "Popescu",
                        "Elena",
                        emailNou,
                        "0734567890"
                );

        HttpEntity<CerereModificarePacient> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<PacientDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + pacient.getIdUtilizator(),
                        HttpMethod.PUT,
                        cerere,
                        PacientDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        PacientDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertEquals(
                pacient.getIdUtilizator(),
                rezultat.idUtilizator()
        );

        assertEquals("Elena", rezultat.prenume());

        assertEquals(emailNou, rezultat.email());

        assertEquals("0734567890", rezultat.telefon());

        Pacient pacientModificat = assertInstanceOf(
                Pacient.class,
                utilizatorRepository
                        .findById(pacient.getIdUtilizator())
                        .orElseThrow()
        );

        assertEquals(
                "Elena",
                pacientModificat.getPrenume()
        );

        assertEquals(
                "0734567890",
                pacientModificat.getTelefon()
        );
    }

    // Testarea dezactivarii contului unui pacient
    @Test
    void testDezactivarePacient() {

        String token = autentificaAdministrator();

        ResponseEntity<Void> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + pacient.getIdUtilizator()
                                + "/dezactivare",
                        HttpMethod.PATCH,
                        new HttpEntity<>(creeazaHeadere(token)),
                        Void.class
                );

        assertEquals(
                HttpStatus.NO_CONTENT,
                raspuns.getStatusCode()
        );

        Pacient pacientDezactivat = assertInstanceOf(
                Pacient.class,
                utilizatorRepository
                        .findById(pacient.getIdUtilizator())
                        .orElseThrow()
        );

        assertFalse(pacientDezactivat.isActiv());
    }

    // Testarea listarii pacientilor fara autentificare
    @Test
    void testListarePacientiFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.getForEntity(
                        baseUrl,
                        PacientDTO[].class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea accesului fara rol de administrator
    @Test
    void testListarePacientiAccesInterzis() {

        String token = autentifica(emailPacient);

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        PacientDTO[].class
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exceptie.getStatusCode()
        );
    }

    // Testarea crearii unui pacient cu date invalide
    @Test
    void testCrearePacientDateInvalide() {

        String token = autentificaAdministrator();

        CerereCrearePacient dto = new CerereCrearePacient(
                "",
                "",
                "email-invalid",
                "",
                ""
        );

        HttpEntity<CerereCrearePacient> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        PacientDTO.class
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exceptie.getStatusCode()
        );
    }

    // Testarea dezactivarii fara autentificare
    @Test
    void testDezactivarePacientFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/" + pacient.getIdUtilizator()
                                + "/dezactivare",
                        HttpMethod.PATCH,
                        HttpEntity.EMPTY,
                        Void.class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );

        assertTrue(
                utilizatorRepository
                        .findById(pacient.getIdUtilizator())
                        .orElseThrow()
                        .isActiv()
        );
    }

    // Crearea si autentificarea unui administrator
    private String autentificaAdministrator() {

        Long id = generatorId.urmatorulId();

        String email = "adminpacient" + id + "@test.ro";

        Administrator administrator = new Administrator(
                id,
                "Administrator",
                "Test",
                new AdresaEmail(email),
                parolaService.genereazaHash(PAROLA)
        );

        utilizatorRepository.saveAndFlush(administrator);

        return autentifica(email);
    }

    // Autentificarea unui utilizator
    private String autentifica(String email) {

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