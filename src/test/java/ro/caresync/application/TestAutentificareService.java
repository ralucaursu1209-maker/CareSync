package ro.caresync.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Pacient;
import ro.caresync.services.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TestAutentificareService {

    private IAutentificareService autentificare;
    private IParolaService parole;
    private Pacient pacient;
    private GeneratorId generatorId;

    @BeforeEach
    void pregateste() {
        generatorId = new GeneratorId();

        IUtilizatorEntityRepository utilizatori =
                new UtilizatorEntityRepositoryImpl();

        parole = new ParolaServiceImpl();

        pacient = new Pacient(
                generatorId.urmatorulId(),
                "Pop",
                "Ana",
                new AdresaEmail("ana@example.com"),
                parole.genereazaHash("ParolaPacient123!"),
                "0700000001"
        );

        utilizatori.salveaza(pacient);

        autentificare = new AutentificareServiceImpl(
                utilizatori, parole
        );
    }

    @Test
    void parolaCorectaCreeazaSesiune() {
        String token = autentificare.autentifica(
                pacient.getEmail(), "ParolaPacient123!"
        );

        assertFalse(token.isBlank());

        assertEquals(
                pacient.getIdUtilizator(),
                autentificare.utilizatorAutentificat(token)
        );
    }

    @Test
    void parolaGresitaEsteRespinsa() {
        assertThrows(
                SecurityException.class,
                () -> autentificare.autentifica(
                        pacient.getEmail(), "ParolaGresita123!"
                )
        );
    }

    @Test
    void emailulNecunoscutEsteRespins() {
        assertThrows(
                SecurityException.class,
                () -> autentificare.autentifica(
                        new AdresaEmail("necunoscut@example.com"),
                        "ParolaPacient123!"
                )
        );
    }

    @Test
    void contulDezactivatNuSePoateAutentifica() {
        pacient.dezactiveaza();

        assertThrows(
                SecurityException.class,
                () -> autentificare.autentifica(
                        pacient.getEmail(), "ParolaPacient123!"
                )
        );
    }

    @Test
    void dezactivareaInvalideazaSesiuneaExistenta() {
        String token = autentificare.autentifica(
                pacient.getEmail(), "ParolaPacient123!"
        );

        pacient.dezactiveaza();

        assertThrows(
                SecurityException.class,
                () -> autentificare.utilizatorAutentificat(token)
        );
    }

    @Test
    void deconectareaInvalideazaTokenul() {
        String token = autentificare.autentifica(
                pacient.getEmail(), "ParolaPacient123!"
        );

        autentificare.deconecteaza(token);

        assertThrows(
                SecurityException.class,
                () -> autentificare.utilizatorAutentificat(token)
        );
    }

    @Test
    void tokenulNecunoscutEsteRespins() {
        assertThrows(
                SecurityException.class,
                () -> autentificare.utilizatorAutentificat(
                        "token-inexistent"
                )
        );
    }

    @Test
    void aceeasiParolaProduceHashuriDiferiteSiValide() {
        String primul = parole.genereazaHash("ParolaTest123!");
        String alDoilea = parole.genereazaHash("ParolaTest123!");

        assertNotEquals(primul, alDoilea);

        assertTrue(
                parole.verifica("ParolaTest123!", primul)
        );

        assertTrue(
                parole.verifica("ParolaTest123!", alDoilea)
        );

        assertFalse(
                parole.verifica("AltaParola123!", primul)
        );
    }

    @Test
    void sesiuneaExpiraExactDupaDouaOre() {
        IUtilizatorEntityRepository utilizatori =
                new UtilizatorEntityRepositoryImpl();

        utilizatori.salveaza(pacient);

        Clock ceas = mock(Clock.class);

        Instant inceput =
                Instant.parse("2030-06-10T08:00:00Z");

        when(ceas.instant()).thenReturn(inceput);
        when(ceas.getZone()).thenReturn(ZoneOffset.UTC);

        IAutentificareService serviciu =
                new AutentificareServiceImpl(
                        utilizatori,
                        parole,
                        ceas
                );

        String token = serviciu.autentifica(
                pacient.getEmail(), "ParolaPacient123!"
        );

        // Sesiunea este încă validă imediat înainte de expirare.
        when(ceas.instant()).thenReturn(
                inceput.plusSeconds(7200).minusNanos(1)
        );

        assertEquals(
                pacient.getIdUtilizator(),
                serviciu.utilizatorAutentificat(token)
        );

        // La exact două ore, sesiunea este expirată.
        when(ceas.instant()).thenReturn(
                inceput.plusSeconds(7200)
        );

        assertThrows(
                SecurityException.class,
                () -> serviciu.utilizatorAutentificat(token)
        );

        // Tokenul expirat nu mai poate fi folosit.
        assertThrows(
                SecurityException.class,
                () -> serviciu.utilizatorAutentificat(token)
        );
    }
}