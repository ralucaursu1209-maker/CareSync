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
import ro.caresync.domain.ServiciuMedical;
import ro.caresync.domain.SumaMonetara;
import ro.caresync.dto.ServiciuMedicalDTO;
import ro.caresync.persistence.ServiciuMedicalJpaRepository;
import ro.caresync.persistence.UtilizatorJpaRepository;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestServiciuMedicalRestController {

    @LocalServerPort
    private int port;

    @Autowired
    private ServiciuMedicalJpaRepository serviciuRepository;

    @Autowired
    private UtilizatorJpaRepository utilizatorRepository;

    @Autowired
    private IParolaService parolaService;

    @Autowired
    private GeneratorId generatorId;

    private RestTemplate restTemplate;

    private String baseUrl;

    private ServiciuMedical serviciu;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate(
                new JdkClientHttpRequestFactory()
        );

        baseUrl = "http://localhost:" + port
                + "/caresync/api/servicii-medicale";

        serviciu = serviciuRepository.saveAndFlush(
                new ServiciuMedical(
                        generatorId.urmatorulId(),
                        "Consultatie cardiologie",
                        30,
                        new SumaMonetara(
                                new BigDecimal("200.00"),
                                Currency.getInstance("RON")
                        )
                )
        );
    }

    // Testarea listarii serviciilor medicale
    @Test
    void testListareServiciiMedicale() {

        ResponseEntity<ServiciuMedicalDTO[]> raspuns =
                restTemplate.getForEntity(
                        baseUrl,
                        ServiciuMedicalDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertTrue(
                Arrays.stream(raspuns.getBody())
                        .anyMatch(dto ->
                                serviciu.getIdServiciuMedical()
                                        .equals(dto.idServiciuMedical()))
        );
    }

    // Testarea cautarii unui serviciu medical existent
    @Test
    void testCautareServiciuMedicalDupaId() {

        ResponseEntity<ServiciuMedicalDTO> raspuns =
                restTemplate.getForEntity(
                        baseUrl + "/" + serviciu.getIdServiciuMedical(),
                        ServiciuMedicalDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        ServiciuMedicalDTO dto = raspuns.getBody();

        assertNotNull(dto);

        assertEquals(
                serviciu.getIdServiciuMedical(),
                dto.idServiciuMedical()
        );

        assertEquals("Consultatie cardiologie", dto.denumire());

        assertEquals(30, dto.durataMinute());

        assertEquals(
                0,
                new BigDecimal("200.00").compareTo(dto.tarif())
        );

        assertEquals("RON", dto.moneda());

        assertTrue(dto.activ());
    }

    // Testarea cautarii unui serviciu medical inexistent
    @Test
    void testServiciuMedicalInexistent() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.getForEntity(
                        baseUrl + "/-1",
                        ServiciuMedicalDTO.class
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exceptie.getStatusCode()
        );
    }

    // Testarea adaugarii autorizate a unui serviciu medical
    @Test
    void testAdaugareServiciuMedical() {

        String token = autentificaAdministrator();

        ServiciuMedicalDTO dto = new ServiciuMedicalDTO(
                null,
                "Consultatie neurologie",
                45,
                new BigDecimal("250.00"),
                "RON",
                true
        );

        HttpEntity<ServiciuMedicalDTO> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<ServiciuMedicalDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        ServiciuMedicalDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        ServiciuMedicalDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertNotNull(rezultat.idServiciuMedical());

        assertEquals("Consultatie neurologie", rezultat.denumire());

        assertEquals(45, rezultat.durataMinute());

        assertEquals(
                0,
                new BigDecimal("250.00").compareTo(rezultat.tarif())
        );

        assertEquals("RON", rezultat.moneda());

        assertTrue(rezultat.activ());

        ServiciuMedical serviciuSalvat = serviciuRepository
                .findById(rezultat.idServiciuMedical())
                .orElseThrow();

        assertEquals(
                "Consultatie neurologie",
                serviciuSalvat.getDenumire()
        );

        assertEquals(45, serviciuSalvat.getDurataMinute());

        assertEquals(
                0,
                new BigDecimal("250.00")
                        .compareTo(serviciuSalvat.getTarif().valoare())
        );

        assertTrue(serviciuSalvat.isActiv());
    }

    // Testarea modificarii autorizate a unui serviciu medical
    @Test
    void testModificareServiciuMedical() {

        String token = autentificaAdministrator();

        ServiciuMedicalDTO dto = new ServiciuMedicalDTO(
                serviciu.getIdServiciuMedical(),
                "Consultatie cardiologie actualizata",
                60,
                new BigDecimal("300.00"),
                "RON",
                true
        );

        HttpEntity<ServiciuMedicalDTO> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<ServiciuMedicalDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + serviciu.getIdServiciuMedical(),
                        HttpMethod.PUT,
                        cerere,
                        ServiciuMedicalDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        ServiciuMedicalDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertEquals(
                serviciu.getIdServiciuMedical(),
                rezultat.idServiciuMedical()
        );

        assertEquals(
                "Consultatie cardiologie actualizata",
                rezultat.denumire()
        );

        assertEquals(60, rezultat.durataMinute());

        assertEquals(
                0,
                new BigDecimal("300.00").compareTo(rezultat.tarif())
        );

        ServiciuMedical serviciuModificat = serviciuRepository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertEquals(
                "Consultatie cardiologie actualizata",
                serviciuModificat.getDenumire()
        );

        assertEquals(60, serviciuModificat.getDurataMinute());

        assertEquals(
                0,
                new BigDecimal("300.00")
                        .compareTo(serviciuModificat.getTarif().valoare())
        );
    }

    // Testarea dezactivarii unui serviciu medical
    @Test
    void testDezactivareServiciuMedical() {

        String token = autentificaAdministrator();

        HttpEntity<Void> cerere =
                new HttpEntity<>(creeazaHeadere(token));

        ResponseEntity<Void> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + serviciu.getIdServiciuMedical()
                                + "/dezactivare",
                        HttpMethod.PATCH,
                        cerere,
                        Void.class
                );

        assertEquals(
                HttpStatus.NO_CONTENT,
                raspuns.getStatusCode()
        );

        ServiciuMedical serviciuDezactivat = serviciuRepository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertFalse(serviciuDezactivat.isActiv());
    }

    // Testarea reactivarii unui serviciu medical
    @Test
    void testActivareServiciuMedical() {

        serviciu.dezactiveaza();

        serviciuRepository.saveAndFlush(serviciu);

        String token = autentificaAdministrator();

        HttpEntity<Void> cerere =
                new HttpEntity<>(creeazaHeadere(token));

        ResponseEntity<Void> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + serviciu.getIdServiciuMedical()
                                + "/activare",
                        HttpMethod.PATCH,
                        cerere,
                        Void.class
                );

        assertEquals(
                HttpStatus.NO_CONTENT,
                raspuns.getStatusCode()
        );

        ServiciuMedical serviciuActivat = serviciuRepository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertTrue(serviciuActivat.isActiv());
    }

    // Testarea adaugarii fara autentificare
    @Test
    void testAdaugareServiciuMedicalFaraToken() {

        ServiciuMedicalDTO dto = new ServiciuMedicalDTO(
                null,
                "Consultatie dermatologie",
                30,
                new BigDecimal("150.00"),
                "RON",
                true
        );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl,
                        dto,
                        ServiciuMedicalDTO.class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea validarii datelor unui serviciu medical
    @Test
    void testAdaugareServiciuMedicalDateInvalide() {

        String token = autentificaAdministrator();

        ServiciuMedicalDTO dto = new ServiciuMedicalDTO(
                null,
                "",
                -30,
                new BigDecimal("-100.00"),
                "",
                true
        );

        HttpEntity<ServiciuMedicalDTO> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        ServiciuMedicalDTO.class
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exceptie.getStatusCode()
        );
    }

    // Testarea dezactivarii fara autentificare
    @Test
    void testDezactivareServiciuMedicalFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/" + serviciu.getIdServiciuMedical()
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

        ServiciuMedical serviciuNemodificat = serviciuRepository
                .findById(serviciu.getIdServiciuMedical())
                .orElseThrow();

        assertTrue(serviciuNemodificat.isActiv());
    }

    // Crearea si autentificarea unui administrator de test
    private String autentificaAdministrator() {

        Long id = generatorId.urmatorulId();

        String email = "adminserviciu" + id + "@test.ro";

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