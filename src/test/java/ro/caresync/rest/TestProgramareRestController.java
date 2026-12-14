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

import ro.caresync.domain.*;
import ro.caresync.dto.ProgramareDTO;
import ro.caresync.persistence.*;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;

import ro.caresync.rest.AutentificareRestController.CerereAutentificare;
import ro.caresync.rest.AutentificareRestController.RaspunsAutentificare;
import ro.caresync.rest.ProgramareRestController.CerereCreareProgramare;
import ro.caresync.rest.ProgramareRestController.CerereReprogramare;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("rest-test")
class TestProgramareRestController {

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
    private ProgramLucruMedicJpaRepository programLucruRepository;

    @Autowired
    private IParolaService parolaService;

    @Autowired
    private GeneratorId generatorId;

    private RestTemplate restTemplate;

    private String baseUrl;

    private Administrator administrator;

    private Pacient pacient;

    private Medic medic;

    private Cabinet cabinet;

    private ServiciuMedical serviciu;

    private Programare programare;

    private LocalDateTime inceput;

    private static final String PAROLA = "ParolaTest123!";

    @BeforeEach
    void initializare() {

        restTemplate = new RestTemplate(
                new JdkClientHttpRequestFactory()
        );

        baseUrl = "http://localhost:" + port
                + "/caresync/api/programari";

        Long idAdministrator = generatorId.urmatorulId();

        administrator = utilizatorRepository.saveAndFlush(
                new Administrator(
                        idAdministrator,
                        "Administrator",
                        "Test",
                        new AdresaEmail(
                                "adminprogramare" + idAdministrator
                                        + "@test.ro"
                        ),
                        parolaService.genereazaHash(PAROLA)
                )
        );

        Long idPacient = generatorId.urmatorulId();

        pacient = utilizatorRepository.saveAndFlush(
                new Pacient(
                        idPacient,
                        "Popescu",
                        "Maria",
                        new AdresaEmail(
                                "pacientprogramare" + idPacient
                                        + "@test.ro"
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
                                "medicprogramare" + idMedic
                                        + "@test.ro"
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

        inceput = LocalDateTime.now()
                .plusDays(2)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        programLucruRepository.saveAndFlush(
                new ProgramLucruMedic(
                        generatorId.urmatorulId(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        new IntervalOrar(
                                inceput.minusHours(1),
                                inceput.plusHours(6)
                        )
                )
        );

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
                        LocalDateTime.now()
                )
        );
    }

    // Testarea listarii programarilor de catre administrator
    @Test
    void testListareProgramari() {

        String token = autentifica(
                administrator.getEmail().valoare()
        );

        ResponseEntity<ProgramareDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ProgramareDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        assertNotNull(raspuns.getBody());

        assertTrue(
                Arrays.stream(raspuns.getBody())
                        .anyMatch(dto ->
                                programare.getIdProgramare()
                                        .equals(dto.idProgramare()))
        );
    }

    // Testarea cautarii unei programari dupa ID
    @Test
    void testCautareProgramareDupaId() {

        String token = autentifica(
                administrator.getEmail().valoare()
        );

        ResponseEntity<ProgramareDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + programare.getIdProgramare(),
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ProgramareDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        ProgramareDTO dto = raspuns.getBody();

        assertNotNull(dto);

        assertEquals(
                programare.getIdProgramare(),
                dto.idProgramare()
        );

        assertEquals(
                pacient.getIdUtilizator(),
                dto.idPacient()
        );

        assertEquals(
                medic.getIdUtilizator(),
                dto.idMedic()
        );

        assertEquals(
                cabinet.getIdCabinet(),
                dto.idCabinet()
        );

        assertEquals(
                serviciu.getIdServiciuMedical(),
                dto.idServiciuMedical()
        );

        assertEquals(inceput, dto.inceput());

        assertEquals(
                inceput.plusMinutes(30),
                dto.sfarsit()
        );

        assertEquals(
                0,
                new BigDecimal("200.00")
                        .compareTo(dto.tarifRezervat())
        );

        assertEquals("RON", dto.moneda());

        assertEquals(
                programare.getStatus().name(),
                dto.status()
        );
    }

    // Testarea cautarii unei programari inexistente
    @Test
    void testProgramareInexistenta() {

        String token = autentifica(
                administrator.getEmail().valoare()
        );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/-1",
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ProgramareDTO.class
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exceptie.getStatusCode()
        );
    }

    // Testarea crearii unei programari
    @Test
    void testCreareProgramare() {

        String token = autentifica(
                pacient.getEmail().valoare()
        );

        LocalDateTime inceputNou = inceput.plusHours(1);

        CerereCreareProgramare dto =
                new CerereCreareProgramare(
                        pacient.getIdUtilizator(),
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        serviciu.getIdServiciuMedical(),
                        inceputNou
                );

        HttpEntity<CerereCreareProgramare> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<ProgramareDTO> raspuns =
                restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        ProgramareDTO.class
                );

        assertEquals(
                HttpStatus.CREATED,
                raspuns.getStatusCode()
        );

        ProgramareDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertNotNull(rezultat.idProgramare());

        assertEquals(
                pacient.getIdUtilizator(),
                rezultat.idPacient()
        );

        assertEquals(
                medic.getIdUtilizator(),
                rezultat.idMedic()
        );

        assertEquals(inceputNou, rezultat.inceput());

        assertEquals(
                inceputNou.plusMinutes(30),
                rezultat.sfarsit()
        );

        Programare programareSalvata = programareRepository
                .findById(rezultat.idProgramare())
                .orElseThrow();

        assertEquals(
                pacient.getIdUtilizator(),
                programareSalvata.getIdPacient()
        );

        assertEquals(
                inceputNou,
                programareSalvata.getInterval().inceput()
        );
    }

    // Testarea reprogramarii
    @Test
    void testReprogramare() {

        String token = autentifica(
                pacient.getEmail().valoare()
        );

        LocalDateTime inceputNou = inceput.plusHours(2);

        CerereReprogramare dto =
                new CerereReprogramare(
                        medic.getIdUtilizator(),
                        cabinet.getIdCabinet(),
                        serviciu.getIdServiciuMedical(),
                        inceputNou
                );

        HttpEntity<CerereReprogramare> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        ResponseEntity<ProgramareDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + programare.getIdProgramare(),
                        HttpMethod.PUT,
                        cerere,
                        ProgramareDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        ProgramareDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertEquals(
                programare.getIdProgramare(),
                rezultat.idProgramare()
        );

        assertEquals(inceputNou, rezultat.inceput());

        assertEquals(
                inceputNou.plusMinutes(30),
                rezultat.sfarsit()
        );

        Programare programareModificata = programareRepository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                inceputNou,
                programareModificata.getInterval().inceput()
        );
    }

    // Testarea anularii unei programari
    @Test
    void testAnulareProgramare() {

        String token = autentifica(
                pacient.getEmail().valoare()
        );

        ResponseEntity<ProgramareDTO> raspuns =
                restTemplate.exchange(
                        baseUrl + "/" + programare.getIdProgramare()
                                + "/anulare",
                        HttpMethod.PATCH,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ProgramareDTO.class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        ProgramareDTO rezultat = raspuns.getBody();

        assertNotNull(rezultat);

        assertEquals("ANULATA", rezultat.status());

        Programare programareAnulata = programareRepository
                .findById(programare.getIdProgramare())
                .orElseThrow();

        assertEquals(
                "ANULATA",
                programareAnulata.getStatus().name()
        );
    }

    // Testarea vizualizarii programarilor proprii
    @Test
    void testListareProgramariPacient() {

        String token = autentifica(
                pacient.getEmail().valoare()
        );

        ResponseEntity<ProgramareDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ProgramareDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        ProgramareDTO[] programari = raspuns.getBody();

        assertNotNull(programari);

        assertTrue(
                Arrays.stream(programari)
                        .anyMatch(dto ->
                                programare.getIdProgramare()
                                        .equals(dto.idProgramare()))
        );

        assertTrue(
                Arrays.stream(programari)
                        .allMatch(dto ->
                                pacient.getIdUtilizator()
                                        .equals(dto.idPacient()))
        );
    }

    // Testarea vizualizarii programarilor medicului
    @Test
    void testListareProgramariMedic() {

        String token = autentifica(
                medic.getEmail().valoare()
        );

        ResponseEntity<ProgramareDTO[]> raspuns =
                restTemplate.exchange(
                        baseUrl,
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ProgramareDTO[].class
                );

        assertEquals(HttpStatus.OK, raspuns.getStatusCode());

        ProgramareDTO[] programari = raspuns.getBody();

        assertNotNull(programari);

        assertTrue(
                Arrays.stream(programari)
                        .anyMatch(dto ->
                                programare.getIdProgramare()
                                        .equals(dto.idProgramare()))
        );

        assertTrue(
                Arrays.stream(programari)
                        .allMatch(dto ->
                                medic.getIdUtilizator()
                                        .equals(dto.idMedic()))
        );
    }

    // Testarea accesului la programarea altui pacient
    @Test
    void testAccesProgramareAltPacient() {

        Long id = generatorId.urmatorulId();

        Pacient altPacient = utilizatorRepository.saveAndFlush(
                new Pacient(
                        id,
                        "Vasilescu",
                        "Elena",
                        new AdresaEmail(
                                "altpacient" + id + "@test.ro"
                        ),
                        parolaService.genereazaHash(PAROLA),
                        "0723456789"
                )
        );

        String token = autentifica(
                altPacient.getEmail().valoare()
        );

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.exchange(
                        baseUrl + "/" + programare.getIdProgramare(),
                        HttpMethod.GET,
                        new HttpEntity<>(creeazaHeadere(token)),
                        ProgramareDTO.class
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exceptie.getStatusCode()
        );
    }

    // Testarea listarii fara autentificare
    @Test
    void testListareProgramariFaraToken() {

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.getForEntity(
                        baseUrl,
                        ProgramareDTO[].class
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exceptie.getStatusCode()
        );
    }

    // Testarea crearii unei programari cu date invalide
    @Test
    void testCreareProgramareDateInvalide() {

        String token = autentifica(
                pacient.getEmail().valoare()
        );

        CerereCreareProgramare dto =
                new CerereCreareProgramare(
                        null,
                        null,
                        null,
                        null,
                        null
                );

        HttpEntity<CerereCreareProgramare> cerere =
                new HttpEntity<>(dto, creeazaHeadere(token));

        HttpClientErrorException exceptie = assertThrows(
                HttpClientErrorException.class,
                () -> restTemplate.postForEntity(
                        baseUrl,
                        cerere,
                        ProgramareDTO.class
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exceptie.getStatusCode()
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