package ro.caresync.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ro.caresync.domain.*;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;
import ro.caresync.services.IUtilizatorEntityRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Currency;

@Component
@Profile("demo")
public class InitializareDateDemo implements CommandLineRunner {

    private final IUtilizatorEntityRepository utilizatori;
    private final IParolaService parole;
    private final IAutentificareService autentificare;
    private final IAdministrareConturiWorkflowService conturi;
    private final IAdministrareClinicaWorkflowService clinica;
    private final IProgramareWorkflowService programari;
    private final GeneratorId generatorId;

    @Autowired
    public InitializareDateDemo(
            IUtilizatorEntityRepository utilizatori,
            IParolaService parole,
            IAutentificareService autentificare,
            IAdministrareConturiWorkflowService conturi,
            IAdministrareClinicaWorkflowService clinica,
            IProgramareWorkflowService programari,
            GeneratorId generatorId
    ) {
        this.utilizatori = utilizatori;
        this.parole = parole;
        this.autentificare = autentificare;
        this.conturi = conturi;
        this.clinica = clinica;
        this.programari = programari;
        this.generatorId = generatorId;
    }

    @Override
    public void run(String... args) {
        if (!utilizatori.toate().isEmpty()) {
            return;
        }

        Administrator administrator = new Administrator(
                generatorId.urmatorulId(),
                "Admin",
                "Demo",
                new AdresaEmail("admin@example.com"),
                parole.genereazaHash("DemoAdmin123!")
        );

        utilizatori.salveaza(administrator);

        String token = autentificare.autentifica(
                administrator.getEmail(),
                "DemoAdmin123!"
        );

        try {
            Pacient pacient = conturi.creeazaPacient(
                    token,
                    "Pop",
                    "Ana",
                    new AdresaEmail("pacient@example.com"),
                    "DemoPacient123!",
                    "0700000001"
            );

            Medic medic = conturi.creeazaMedic(
                    token,
                    "Ionescu",
                    "Maria",
                    new AdresaEmail("medic@example.com"),
                    "DemoMedic123!",
                    "Cardiologie"
            );

            Cabinet cabinet = clinica.adaugaCabinet(
                    token,
                    "Cabinet cardiologie",
                    "Etaj 1"
            );

            ServiciuMedical serviciu = clinica.adaugaServiciuMedical(
                    token,
                    "Consultație cardiologie",
                    30,
                    new SumaMonetara(
                            new BigDecimal("200"),
                            Currency.getInstance("RON")
                    )
            );

            LocalDateTime zi = LocalDateTime.now()
                    .plusDays(1)
                    .withHour(0)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0);

            clinica.adaugaProgramLucru(
                    token,
                    medic.getIdUtilizator(),
                    cabinet.getIdCabinet(),
                    new IntervalOrar(
                            zi.withHour(9),
                            zi.withHour(17)
                    )
            );

            programari.creeazaProgramare(
                    token,
                    pacient.getIdUtilizator(),
                    medic.getIdUtilizator(),
                    cabinet.getIdCabinet(),
                    serviciu.getIdServiciuMedical(),
                    zi.withHour(10)
            );

            System.out.println(
                    "CareSync: datele demonstrative au fost inițializate."
            );
        } finally {
            autentificare.deconecteaza(token);
        }
    }
}