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

import ro.caresync.domain.*;
import ro.caresync.dto.ConsultatieDTO;
import ro.caresync.persistence.*;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;
import ro.caresync.rest.ConsultatieRestController.CerereInregistrareConsultatie;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestConsultatieRestController {

    @LocalServerPort
    private int port;

    @Autowired
    private UtilizatorJpaRepository utilizatorRepository;

    @Autowired
    private CabinetJpaRepository cabinetRepository;

    @Autowired
    private ServiciuMedicalJpaRepository serviciuRepository;

    @Autowired
    private ProgramareJpaRepository programareRepository;

    @Autowired
    private ConsultatieJpaRepository consultatieRepository;

    @Autowired
    private IParolaService parolaService;

    @Autowired
    private GeneratorId generatorId;

    private RestTemplate restTemplate;

    private String baseUrl;

    private Pacient pacient;

    private Medic medic;

    private Programare programare;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate();

        baseUrl = "http://localhost:" + port
                + "/caresync/api/consultatii";

        Long idPacient = generatorId.urmatorulId();

        pacient = utilizatorRepository.saveAndFlush(
                new Pacient(
                        idPacient,
                        "Popescu",
                        "Maria",
                        new AdresaEmail(
                                "pacientconsultatie" + idPacient + "@test.ro"
                        ),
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
                                "medicconsultatie" + idMedic + "@test.ro"
                        ),
                        parolaService.genereazaHash(PAROLA),
                        "Cardiologie"
                )
        );

        Cabinet cabinet = cabinetRepository.saveAndFlush(
                new Cabinet(
                        generatorId.urmatorulId(),
                        "Cabinet cardiologie",
                        "Etajul 1"
                )
        );

        ServiciuMedical serviciu = serviciuRepository.saveAndFlush(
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

        LocalDateTime inceput = LocalDateTime.now()
                .minusMinutes(15)
                .withNano(0);

        programare = programareRepository.saveAndFlush(
                new Programare(
                        generatorId.urmatorulId(),
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        serviciu.getIdServiciuMedical(),
                        new IntervalOrar(
                                inceput,
                                inceput.plusMinutes(30)
                        ),
                        serviciu.getTarif(),
                        inceput.minusDays(1)
                )
        );
    }

    // Testarea inregistrarii unei consultatii
    @Test
    void testInregistrareConsultatie() {

        ConsultatieDTO rezultat = inregistreazaConsultatie();

        assertNotNull(rezultat.idConsultatie());

        assertEquals(
                programare.getIdProgramare(),
                rezultat.idProgramare()
        );

        assertEquals("Diagnostic de test", rezultat.diagnostic());

        assertEquals("Tratament de test", rezultat.tratament());

        assertTrue(
                consultatieRepository
                        .findById(rezultat.idConsultatie())
                        .isPresent()
        );

        assertEquals(
                "FINALIZATA",
                programareRepository
                        .findById(programare.getIdProgramare())
                        .orElseThrow()
                        .getStatus()
                        .name()
        );
    }

    // Testarea vizualizarii istoricului medical
    @Test
    void testVizualizareIstoricMedical() {

        ConsultatieDTO consultatie = inregistreazaConsultatie();

        String token = autentifica(
                pacient.getEmail().valoare()
        );

        ResponseEntity<ConsultatieDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl + "/pacient/"
                                + pacient.getIdUtilizator(),
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ConsultatieDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertTrue(
                Arrays.stream(raspuns.getBody())
                        .anyMatch(dto ->
                                consultatie.idConsultatie()
                                        .equals(dto.idConsultatie()))
        );
    }

    // Testarea accesului fara autentificare
    @Test
    void testVizualizareIstoricFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.getForEntity(
                        baseUrl + "/pacient/"
                                + pacient.getIdUtilizator(),
                        ConsultatieDTO[].class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    private ConsultatieDTO inregistreazaConsultatie() {

        String token = autentifica(
                medic.getEmail().valoare()
        );

        CerereInregistrareConsultatie dto =
                new CerereInregistrareConsultatie(
                        programare.getIdProgramare(),
                        "Diagnostic de test",
                        "Tratament de test"
                );

        ResponseEntity<ConsultatieDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl,
                        new HttpEntity<>(dto, creeazaHeadere(token)),
                        ConsultatieDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        assertNotNull(raspuns.getBody());

        return raspuns.getBody();
    }

    private String autentifica(String email) {

        ResponseEntity<RaspunsAutentificare> raspuns =
                restTemplate.postForEntity(
                        "http://localhost:" + port
                                + "/caresync/api/autentificare/login",
                        new CerereAutentificare(email, PAROLA),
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