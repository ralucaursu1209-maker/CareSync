package ro.caresync.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ro.caresync.domain.AdresaEmail;
import ro.caresync.domain.Utilizator;
import ro.caresync.services.IParolaService;
import ro.caresync.services.IUtilizatorEntityRepository;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AutentificareServiceImpl
        implements IAutentificareService {

    private static final Duration DURATA_SESIUNE =
            Duration.ofHours(2);

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final IParolaService parolaService;
    private final Clock ceas;

    private final SecureRandom random = new SecureRandom();

    private final Map<String, Sesiune> sesiuni =
            new ConcurrentHashMap<>();

    @Autowired
    public AutentificareServiceImpl(
            IUtilizatorEntityRepository utilizatorRepository,
            IParolaService parolaService
    ) {
        this(utilizatorRepository, parolaService, Clock.systemUTC());
    }

    AutentificareServiceImpl(
            IUtilizatorEntityRepository utilizatorRepository,
            IParolaService parolaService,
            Clock ceas
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.parolaService = parolaService;
        this.ceas = Objects.requireNonNull(
                ceas,
                "Ceasul este obligatoriu."
        );
    }

    @Override
    public String autentifica(AdresaEmail email, String parola) {
        if (email == null || parola == null) {
            throw accesRespins();
        }

        Utilizator utilizator = utilizatorRepository
                .cautaDupaEmail(email)
                .orElseThrow(this::accesRespins);

        if (!utilizator.isActiv()
                || !parolaService.verifica(
                parola,
                utilizator.getHashParola()
        )) {
            throw accesRespins();
        }

        Instant acum = ceas.instant();

        sesiuni.entrySet().removeIf(
                intrare -> !acum.isBefore(
                        intrare.getValue().expiraLa()
                )
        );

        Sesiune sesiune = new Sesiune(
                utilizator.getIdUtilizator(),
                acum.plus(DURATA_SESIUNE)
        );

        String token;

        do {
            byte[] octeti = new byte[32];
            random.nextBytes(octeti);

            token = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(octeti);
        } while (sesiuni.putIfAbsent(token, sesiune) != null);

        return token;
    }

    @Override
    public Long utilizatorAutentificat(String token) {
        if (token == null || token.isBlank()) {
            throw accesRespins();
        }

        Sesiune sesiune = sesiuni.get(token);

        if (sesiune == null) {
            throw accesRespins();
        }

        if (!ceas.instant().isBefore(sesiune.expiraLa())) {
            sesiuni.remove(token, sesiune);
            throw accesRespins();
        }

        Utilizator utilizator = utilizatorRepository
                .cautaDupaId(sesiune.idUtilizator())
                .orElse(null);

        if (utilizator == null || !utilizator.isActiv()) {
            sesiuni.remove(token, sesiune);
            throw accesRespins();
        }

        return utilizator.getIdUtilizator();
    }

    @Override
    public void deconecteaza(String token) {
        if (token != null) {
            sesiuni.remove(token);
        }
    }

    private SecurityException accesRespins() {
        return new SecurityException(
                "Autentificare sau sesiune nevalidă."
        );
    }

    private record Sesiune(
            Long idUtilizator,
            Instant expiraLa
    ) {
    }
}