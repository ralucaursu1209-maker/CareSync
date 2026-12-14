package ro.caresync.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class ProgramareWorkflowServiceImpl
        implements IProgramareWorkflowService {

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final IProgramareEntityRepository programareRepository;
    private final IProgramareDomainService programareService;
    private final ICabinetEntityRepository cabinetRepository;
    private final IServiciuMedicalEntityRepository serviciuRepository;
    private final IAutentificareService autentificareService;

    @Autowired
    public ProgramareWorkflowServiceImpl(
            IUtilizatorEntityRepository utilizatorRepository,
            IProgramareEntityRepository programareRepository,
            IProgramareDomainService programareService,
            ICabinetEntityRepository cabinetRepository,
            IServiciuMedicalEntityRepository serviciuRepository,
            IAutentificareService autentificareService
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.programareRepository = programareRepository;
        this.programareService = programareService;
        this.cabinetRepository = cabinetRepository;
        this.serviciuRepository = serviciuRepository;
        this.autentificareService = autentificareService;
    }

    @Override
    public Programare creeazaProgramare(
            String token,
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            Long idServiciuMedical,
            LocalDateTime inceput
    ) {
        Utilizator solicitant = solicitantAutentificat(token);

        boolean administrator = solicitant instanceof Administrator;

        boolean pacientPropriu = solicitant instanceof Pacient
                && solicitant.getIdUtilizator().equals(idPacient);

        if (!administrator && !pacientPropriu) {
            throw new SecurityException(
                    "Nu ai dreptul să creezi această programare."
            );
        }

        Utilizator pacient = utilizatorActiv(idPacient);
        Utilizator medic = utilizatorActiv(idMedic);

        if (!(pacient instanceof Pacient)) {
            throw new IllegalArgumentException(
                    "Contul selectat nu este un pacient."
            );
        }

        if (!(medic instanceof Medic)) {
            throw new IllegalArgumentException(
                    "Contul selectat nu este un medic."
            );
        }

        verificaCabinet(idCabinet);

        ServiciuMedical serviciu = serviciuActiv(idServiciuMedical);

        return programareService.creeazaProgramare(
                idPacient,
                idMedic,
                idCabinet,
                serviciu,
                inceput,
                LocalDateTime.now()
        );
    }

    @Override
    public Programare anuleazaProgramare(
            String token,
            Long idProgramare
    ) {
        Utilizator solicitant = solicitantAutentificat(token);
        Programare programare = gasesteProgramare(idProgramare);

        verificaDreptModificare(solicitant, programare);

        return programareService.anuleazaProgramare(
                idProgramare,
                LocalDateTime.now()
        );
    }

    @Override
    public Programare reprogrameazaProgramare(
            String token,
            Long idProgramare,
            IntervalOrar intervalNou
    ) {
        Utilizator solicitant = solicitantAutentificat(token);
        Programare programare = gasesteProgramare(idProgramare);

        verificaDreptModificare(solicitant, programare);

        Utilizator medic = utilizatorActiv(
                programare.getIdMedic()
        );

        Utilizator pacient = utilizatorActiv(
                programare.getIdPacient()
        );

        if (!(medic instanceof Medic) || !(pacient instanceof Pacient)) {
            throw new IllegalStateException(
                    "Programarea nu are un medic și un pacient valizi."
            );
        }

        verificaCabinet(programare.getIdCabinet());

        return programareService.reprogrameazaProgramare(
                idProgramare,
                intervalNou,
                LocalDateTime.now()
        );
    }

    @Override
    public Programare reprogrameazaProgramare(
            String token,
            Long idProgramare,
            Long idMedicNou,
            Long idCabinetNou,
            Long idServiciuMedicalNou,
            LocalDateTime inceputNou
    ) {
        synchronized (programareService) {
            Utilizator solicitant = solicitantAutentificat(token);
            Programare programare = gasesteProgramare(idProgramare);

            verificaDreptModificare(solicitant, programare);

            Utilizator pacient = utilizatorActiv(
                    programare.getIdPacient()
            );

            if (!(pacient instanceof Pacient)) {
                throw new IllegalStateException(
                        "Programarea nu are un pacient valid."
                );
            }

            Utilizator medic = utilizatorActiv(idMedicNou);

            if (!(medic instanceof Medic)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un medic."
                );
            }

            verificaCabinet(idCabinetNou);

            ServiciuMedical serviciuNou =
                    serviciuActiv(idServiciuMedicalNou);

            return programareService.reprogrameazaProgramare(
                    idProgramare,
                    idMedicNou,
                    idCabinetNou,
                    serviciuNou,
                    inceputNou,
                    LocalDateTime.now()
            );
        }
    }

    @Override
    public List<Programare> vizualizeazaProgramari(String token) {
        Utilizator utilizator = solicitantAutentificat(token);
        Long idUtilizator = utilizator.getIdUtilizator();

        if (utilizator instanceof Administrator) {
            return programareRepository.toate();
        }

        if (utilizator instanceof Pacient) {
            return programareRepository.cautaDupaPacient(idUtilizator);
        }

        if (utilizator instanceof Medic) {
            return programareRepository.cautaDupaMedic(idUtilizator);
        }

        throw new SecurityException("Rol neacceptat.");
    }

    @Override
    public List<Medic> mediciDisponibiliPentruSelectie(String token) {
        solicitantAutentificat(token);

        return utilizatorRepository.toate()
                .stream()
                .filter(Utilizator::isActiv)
                .filter(u -> u instanceof Medic)
                .map(u -> (Medic) u)
                .sorted(
                        Comparator.comparing(Medic::getNume)
                                .thenComparing(Medic::getPrenume)
                                .thenComparing(Medic::getIdUtilizator)
                )
                .toList();
    }

    @Override
    public List<Cabinet> cabinetePentruSelectie(String token) {
        solicitantAutentificat(token);

        return cabinetRepository.toate()
                .stream()
                .sorted(
                        Comparator.comparing(Cabinet::getDenumire)
                                .thenComparing(Cabinet::getIdCabinet)
                )
                .toList();
    }

    @Override
    public List<ServiciuMedical> serviciiMedicaleActive(String token) {
        solicitantAutentificat(token);

        return serviciuRepository.toate()
                .stream()
                .filter(ServiciuMedical::isActiv)
                .sorted(
                        Comparator.comparing(ServiciuMedical::getDenumire)
                                .thenComparing(
                                        ServiciuMedical::getIdServiciuMedical
                                )
                )
                .toList();
    }

    @Override
    public List<IntervalOrar> intervaleDisponibile(
            String token,
            Long idPacient,
            Long idMedic,
            Long idCabinet,
            Long idServiciuMedical,
            IntervalOrar perioada
    ) {
        synchronized (programareService) {
            Utilizator solicitant = solicitantAutentificat(token);

            boolean administrator =
                    solicitant instanceof Administrator;

            boolean pacientPropriu = solicitant instanceof Pacient
                    && solicitant.getIdUtilizator().equals(idPacient);

            if (!administrator && !pacientPropriu) {
                throw new SecurityException(
                        "Nu poți căuta intervale pentru acest pacient."
                );
            }

            Utilizator pacient = utilizatorActiv(idPacient);
            Utilizator medic = utilizatorActiv(idMedic);

            if (!(pacient instanceof Pacient)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un pacient."
                );
            }

            if (!(medic instanceof Medic)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un medic."
                );
            }

            verificaCabinet(idCabinet);

            ServiciuMedical serviciu =
                    serviciuActiv(idServiciuMedical);

            Objects.requireNonNull(
                    perioada,
                    "Perioada de căutare este obligatorie."
            );

            if (Duration.between(
                    perioada.inceput(),
                    perioada.sfarsit()
            ).compareTo(Duration.ofDays(31)) > 0) {
                throw new IllegalArgumentException(
                        "Caută intervale pentru cel mult 31 de zile."
                );
            }

            LocalDateTime acum = LocalDateTime.now();

            LocalDateTime ultimulInceput = perioada.sfarsit()
                    .minusMinutes(serviciu.getDurataMinute());

            List<IntervalOrar> rezultat = new ArrayList<>();

            for (LocalDateTime inceput = perioada.inceput();
                 !inceput.isAfter(ultimulInceput);
                 inceput = inceput.plusMinutes(15)) {

                if (!inceput.isAfter(acum)) {
                    continue;
                }

                IntervalOrar candidat = new IntervalOrar(
                        inceput,
                        inceput.plusMinutes(serviciu.getDurataMinute())
                );

                if (programareService.esteDisponibil(
                        idPacient,
                        idMedic,
                        idCabinet,
                        candidat
                )) {
                    rezultat.add(candidat);
                }
            }

            return List.copyOf(rezultat);
        }
    }

    private Utilizator solicitantAutentificat(String token) {
        Long idUtilizator =
                autentificareService.utilizatorAutentificat(token);

        return utilizatorActiv(idUtilizator);
    }

    private Utilizator utilizatorActiv(Long idUtilizator) {
        Objects.requireNonNull(
                idUtilizator,
                "ID-ul utilizatorului este obligatoriu."
        );

        Utilizator utilizator = utilizatorRepository
                .cautaDupaId(idUtilizator)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu există."
                ));

        if (!utilizator.isActiv()) {
            throw new SecurityException(
                    "Contul este dezactivat."
            );
        }

        return utilizator;
    }

    private Programare gasesteProgramare(Long idProgramare) {
        Objects.requireNonNull(
                idProgramare,
                "ID-ul programării este obligatoriu."
        );

        return programareRepository.cautaDupaId(idProgramare)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Programarea nu există."
                ));
    }

    private void verificaCabinet(Long idCabinet) {
        Objects.requireNonNull(
                idCabinet,
                "ID-ul cabinetului este obligatoriu."
        );

        if (cabinetRepository.cautaDupaId(idCabinet).isEmpty()) {
            throw new IllegalArgumentException(
                    "Cabinetul nu există."
            );
        }
    }

    private ServiciuMedical serviciuActiv(Long idServiciuMedical) {
        Objects.requireNonNull(
                idServiciuMedical,
                "ID-ul serviciului este obligatoriu."
        );

        ServiciuMedical serviciu = serviciuRepository
                .cautaDupaId(idServiciuMedical)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Serviciul medical nu există."
                ));

        if (!serviciu.isActiv()) {
            throw new IllegalStateException(
                    "Serviciul medical este inactiv."
            );
        }

        return serviciu;
    }

    private void verificaDreptModificare(
            Utilizator solicitant,
            Programare programare
    ) {
        boolean administrator = solicitant instanceof Administrator;

        boolean pacientPropriu = solicitant instanceof Pacient
                && solicitant.getIdUtilizator()
                .equals(programare.getIdPacient());

        if (!administrator && !pacientPropriu) {
            throw new SecurityException(
                    "Nu ai dreptul să modifici această programare."
            );
        }
    }
}