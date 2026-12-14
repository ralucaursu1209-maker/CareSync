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
import ro.caresync.domain.Medic;
import ro.caresync.dto.UtilizatorDTO;
import ro.caresync.persistence.UtilizatorJpaRepository;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;
import ro.caresync.rest.UtilizatorRestController.CerereCreareAdministrator;
import ro.caresync.rest.UtilizatorRestController.CerereModificareAdministrator;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestUtilizatorRestController {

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

    private Pacient pacient;

    private Medic medic;

    private String emailAdministrator;

    private String emailPacient;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate(
                new JdkClientHttpRequestFactory()
        );

        baseUrl = "http://localhost:" + port
                + "/caresync/api/utilizatori";

        Long idAdministrator = generatorId.urmatorulId();

        emailAdministrator =
                "administrator" + idAdministrator + "@test.ro";

        administrator = utilizatorRepository.saveAndFlush(
                new Administrator(
                        idAdministrator,
                        "Administrator",
                        "Test",
                        new AdresaEmail(emailAdministrator),
                        parolaService.genereazaHash(PAROLA)
                )
        );

        Long idPacient = generatorId.urmatorulId();

        emailPacient = "pacient" + idPacient + "@test.ro";

        pacient = utilizatorRepository.saveAndFlush(
                new Pacient(
                        idPacient,
                        "Popescu",
                        "Maria",
                        new AdresaEmail(emailPacient),
                        parolaService.genereazaHash(PAROLA),
                        "0712345678"
                )
        );

        Long idMedic = generatorId.urmatorulId();

        medic = utilizatorRepository.saveAndFlush(
                new Medic(
                        idMedic,
                        "Ionescu",
                        "Andrei",
                        new AdresaEmail(
                                "medic" + idMedic + "@test.ro"
                        ),
                        parolaService.genereazaHash(PAROLA),
                        "Cardiologie"
                )
        );
    }

    // Testarea listarii utilizatorilor din toate rolurile
    @Test
    void testListareUtilizatori() {

        String token = autentifica(emailAdministrator);

        ResponseEntity<UtilizatorDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        UtilizatorDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        UtilizatorDTO[] utilizatori = raspuns.getBody();

        assertNotNull(utilizatori);

        assertTrue(
                Arrays.stream(utilizatori)
                        .anyMatch(dto ->
                                administrator.getIdUtilizator()
                                        .equals(dto.idUtilizator()))
        );

        assertTrue(
                Arrays.stream(utilizatori)
                        .anyMatch(dto ->
                                pacient.getIdUtilizator()
                                        .equals(dto.idUtilizator()))
        );

        assertTrue(
                Arrays.stream(utilizatori)
                        .anyMatch(dto ->
                                medic.getIdUtilizator()
                                        .equals(dto.idUtilizator()))
        );
    }

    // Testarea cautarii unui utilizator dupa ID
    @Test
    void testCautareUtilizatorDupaId() {

        String token = autentifica(emailAdministrator);

        ResponseEntity<UtilizatorDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + pacient.getIdUtilizator(),
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        UtilizatorDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        UtilizatorDTO dto = raspuns.getBody();

        assertNotNull(dto);

        assertEquals(
                pacient.getIdUtilizator(),
                dto.idUtilizator()
        );

        assertEquals("Popescu", dto.nume());

        assertEquals("Maria", dto.prenume());

        assertEquals(emailPacient, dto.email());

        assertTrue(dto.activ());

        assertEquals("PACIENT", dto.rol());
    }

    // Testarea cautarii unui utilizator inexistent
    @Test
    void testUtilizatorInexistent() {

        String token = autentifica(emailAdministrator);

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/-1",
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        UtilizatorDTO.class
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exceptie.getStatusCode()
        );
    }

    // Testarea crearii unui administrator
    @Test
    void testCreareAdministrator() {

        String token = autentifica(emailAdministrator);

        String emailNou = "adminnou"
                + generatorId.urmatorulId()
                + "@test.ro";

        CerereCreareAdministrator dto =
                new CerereCreareAdministrator(
                        "Vasilescu",
                        "Elena",
                        emailNou,
                        PAROLA
                );

        HttpEntity<CerereCreareAdministrator> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<UtilizatorDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl + "/administratori",
                        cerere,
                        UtilizatorDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        UtilizatorDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertNotNull(rezultat.idUtilizator());

        assertEquals("Vasilescu", rezultat.nume());

        assertEquals("Elena", rezultat.prenume());

        assertEquals(emailNou, rezultat.email());

        assertEquals("ADMINISTRATOR", rezultat.rol());

        assertTrue(rezultat.activ());

        Administrator administratorSalvat = assertInstanceOf(
                Administrator.class,
                utilizatorRepository
                        .findById(rezultat.idUtilizator())
                        .orElseThrow()
        );

        assertEquals("Vasilescu", administratorSalvat.getNume());

        assertTrue(administratorSalvat.isActiv());
    }

    // Testarea modificarii unui administrator
    @Test
    void testModificareAdministrator() {

        String token = autentifica(emailAdministrator);

        String emailNou = "adminmodificat"
                + generatorId.urmatorulId()
                + "@test.ro";

        CerereModificareAdministrator dto =
                new CerereModificareAdministrator(
                        "Administrator",
                        "Actualizat",
                        emailNou
                );

        HttpEntity<CerereModificareAdministrator> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<UtilizatorDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/administratori/"
                                + administrator.getIdUtilizator(),
                        HttpMethod.PUT,
                        cerere,
                        UtilizatorDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        UtilizatorDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertEquals(
                administrator.getIdUtilizator(),
                rezultat.idUtilizator()
        );

        assertEquals("Actualizat", rezultat.prenume());

        assertEquals(emailNou, rezultat.email());

        Administrator administratorModificat = assertInstanceOf(
                Administrator.class,
                utilizatorRepository
                        .findById(administrator.getIdUtilizator())
                        .orElseThrow()
        );

        assertEquals(
                "Actualizat",
                administratorModificat.getPrenume()
        );

        assertEquals(
                emailNou,
                administratorModificat.getEmail().valoare()
        );
    }

    // Testarea dezactivarii unui utilizator
    @Test
    void testDezactivareUtilizator() {

        String token = autentifica(emailAdministrator);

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

        assertFalse(
                utilizatorRepository
                        .findById(pacient.getIdUtilizator())
                        .orElseThrow()
                        .isActiv()
        );
    }

    // Testarea listarii fara autentificare
    @Test
    void testListareUtilizatoriFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.getForEntity(
                        baseUrl,
                        UtilizatorDTO[].class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea accesului fara rol de administrator
    @Test
    void testListareUtilizatoriAccesInterzis() {

        String token = autentifica(emailPacient);

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        UtilizatorDTO[].class
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exceptie.getStatusCode()
        );
    }

    // Testarea crearii unui administrator cu date invalide
    @Test
    void testCreareAdministratorDateInvalide() {

        String token = autentifica(emailAdministrator);

        CerereCreareAdministrator dto =
                new CerereCreareAdministrator(
                        "",
                        "",
                        "email-invalid",
                        ""
                );

        HttpEntity<CerereCreareAdministrator> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl + "/administratori",
                        cerere,
                        UtilizatorDTO.class
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exceptie.getStatusCode()
        );
    }

    // Testarea dezactivarii fara autentificare
    @Test
    void testDezactivareUtilizatorFaraToken() {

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