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
import ro.caresync.domain.Medic;
import ro.caresync.dto.MedicDTO;
import ro.caresync.persistence.UtilizatorJpaRepository;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;
import ro.caresync.rest.MedicRestController.CerereCreareMedic;
import ro.caresync.rest.MedicRestController.CerereModificareMedic;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestMedicRestController {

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

    private Medic medic;

    private String emailMedic;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate(
                new JdkClientHttpRequestFactory()
        );

        baseUrl = "http://localhost:" + port
                + "/caresync/api/medici";

        Long id = generatorId.urmatorulId();

        emailMedic = "medic" + id + "@test.ro";

        medic = utilizatorRepository.saveAndFlush(
                new Medic(
                        id,
                        "Popescu",
                        "Andrei",
                        new AdresaEmail(emailMedic),
                        parolaService.genereazaHash(PAROLA),
                        "Cardiologie"
                )
        );
    }

    // Testarea listarii medicilor
    @Test
    void testListareMedici() {

        String token = autentificaAdministrator();

        ResponseEntity<MedicDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        MedicDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertTrue(
                Arrays.stream(raspuns.getBody())
                        .anyMatch(dto ->
                                medic.getIdUtilizator()
                                        .equals(dto.idUtilizator()))
        );
    }

    // Testarea cautarii unui medic dupa ID
    @Test
    void testCautareMedicDupaId() {

        String token = autentificaAdministrator();

        ResponseEntity<MedicDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + medic.getIdUtilizator(),
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        MedicDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        MedicDTO dto = raspuns.getBody();

        assertNotNull(dto);

        assertEquals(
                medic.getIdUtilizator(),
                dto.idUtilizator()
        );

        assertEquals("Popescu", dto.nume());

        assertEquals("Andrei", dto.prenume());

        assertEquals(emailMedic, dto.email());

        assertEquals("Cardiologie", dto.specializare());

        assertTrue(dto.activ());
    }

    // Testarea cautarii unui medic inexistent
    @Test
    void testMedicInexistent() {

        String token = autentificaAdministrator();

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/-1",
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        MedicDTO.class
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exceptie.getStatusCode()
        );
    }

    // Testarea crearii unui medic
    @Test
    void testCreareMedic() {

        String token = autentificaAdministrator();

        String emailNou = "medicnou"
                + generatorId.urmatorulId()
                + "@test.ro";

        CerereCreareMedic dto = new CerereCreareMedic(
                "Ionescu",
                "Maria",
                emailNou,
                PAROLA,
                "Neurologie"
        );

        HttpEntity<CerereCreareMedic> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<MedicDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        MedicDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        MedicDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertNotNull(rezultat.idUtilizator());

        assertEquals("Ionescu", rezultat.nume());

        assertEquals("Maria", rezultat.prenume());

        assertEquals(emailNou, rezultat.email());

        assertEquals("Neurologie", rezultat.specializare());

        assertTrue(rezultat.activ());

        Medic medicSalvat = assertInstanceOf(
                Medic.class,
                utilizatorRepository
                        .findById(rezultat.idUtilizator())
                        .orElseThrow()
        );

        assertEquals("Neurologie", medicSalvat.getSpecializare());

        assertTrue(medicSalvat.isActiv());
    }

    // Testarea modificarii unui medic
    @Test
    void testModificareMedic() {

        String token = autentificaAdministrator();

        String emailNou = "medicmodificat"
                + generatorId.urmatorulId()
                + "@test.ro";

        CerereModificareMedic dto =
                new CerereModificareMedic(
                        "Popescu",
                        "Alexandru",
                        emailNou,
                        "Medicina interna"
                );

        HttpEntity<CerereModificareMedic> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<MedicDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + medic.getIdUtilizator(),
                        HttpMethod.PUT,
                        cerere,
                        MedicDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        MedicDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertEquals(
                medic.getIdUtilizator(),
                rezultat.idUtilizator()
        );

        assertEquals("Alexandru", rezultat.prenume());

        assertEquals(emailNou, rezultat.email());

        assertEquals(
                "Medicina interna",
                rezultat.specializare()
        );

        Medic medicModificat = assertInstanceOf(
                Medic.class,
                utilizatorRepository
                        .findById(medic.getIdUtilizator())
                        .orElseThrow()
        );

        assertEquals(
                "Alexandru",
                medicModificat.getPrenume()
        );

        assertEquals(
                "Medicina interna",
                medicModificat.getSpecializare()
        );
    }

    // Testarea dezactivarii contului unui medic
    @Test
    void testDezactivareMedic() {

        String token = autentificaAdministrator();

        ResponseEntity<Void> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + medic.getIdUtilizator()
                                + "/dezactivare",
                        HttpMethod.PATCH,
                        new HttpEntity<>(creeazaHeadere(token)),
                        Void.class
                );

        assertEquals(
                HttpStatus.NO_CONTENT,
                raspuns.getStatusCode()
        );

        Medic medicDezactivat = assertInstanceOf(
                Medic.class,
                utilizatorRepository
                        .findById(medic.getIdUtilizator())
                        .orElseThrow()
        );

        assertFalse(medicDezactivat.isActiv());
    }

    // Testarea listarii medicilor fara autentificare
    @Test
    void testListareMediciFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.getForEntity(
                        baseUrl,
                        MedicDTO[].class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea accesului unui utilizator fara rol de administrator
    @Test
    void testListareMediciAccesInterzis() {

        String token = autentifica(emailMedic);

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        MedicDTO[].class
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exceptie.getStatusCode()
        );
    }

    // Testarea crearii unui medic cu date invalide
    @Test
    void testCreareMedicDateInvalide() {

        String token = autentificaAdministrator();

        CerereCreareMedic dto = new CerereCreareMedic(
                "",
                "",
                "email-invalid",
                "",
                ""
        );

        HttpEntity<CerereCreareMedic> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        MedicDTO.class
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exceptie.getStatusCode()
        );
    }

    // Testarea dezactivarii fara autentificare
    @Test
    void testDezactivareMedicFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/" + medic.getIdUtilizator()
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
                        .findById(medic.getIdUtilizator())
                        .orElseThrow()
                        .isActiv()
        );
    }

    // Crearea si autentificarea unui administrator
    private String autentificaAdministrator() {

        Long id = generatorId.urmatorulId();

        String email = "adminmedic" + id + "@test.ro";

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