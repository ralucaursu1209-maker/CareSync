package ro.caresync.application;

import org.springframework.stereotype.Service;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
@Service
public class ProgramareWorkflowServiceImpl
        implements IProgramareWorkflowService {

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final IProgramareEntityRepository programareRepository;
    private final IProgramareDomainService programareService;
    private final ICabinetEntityRepository cabinetRepository;
    private final IServiciuMedicalEntityRepository serviciuRepository;
    private final IAutentificareService autentificareService;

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
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            UUID serviciuMedicalId,
            LocalDateTime inceput
    ) {
        Utilizator solicitant = solicitantAutentificat(token);

        boolean administrator = solicitant instanceof Administrator;
        boolean pacientPropriu = solicitant instanceof Pacient
                && solicitant.getId().equals(pacientId);

        if (!administrator && !pacientPropriu) {
            throw new SecurityException(
                    "Nu ai dreptul să creezi această programare."
            );
        }

        Utilizator pacient = utilizatorActiv(pacientId);
        Utilizator medic = utilizatorActiv(medicId);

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

        verificaCabinet(cabinetId);
        ServiciuMedical serviciu = serviciuActiv(serviciuMedicalId);

        return programareService.creeazaProgramare(
                pacientId,
                medicId,
                cabinetId,
                serviciu,
                inceput,
                LocalDateTime.now()
        );
    }

    @Override
    public Programare anuleazaProgramare(
            String token,
            UUID programareId
    ) {
        Utilizator solicitant = solicitantAutentificat(token);
        Programare programare = gasesteProgramare(programareId);

        verificaDreptModificare(solicitant, programare);

        return programareService.anuleazaProgramare(
                programareId,
                LocalDateTime.now()
        );
    }

    @Override
    public Programare reprogrameazaProgramare(
            String token,
            UUID programareId,
            IntervalOrar intervalNou
    ) {
        Utilizator solicitant = solicitantAutentificat(token);
        Programare programare = gasesteProgramare(programareId);

        verificaDreptModificare(solicitant, programare);

        Utilizator medic = utilizatorActiv(programare.getMedicId());
        Utilizator pacient = utilizatorActiv(programare.getPacientId());

        if (!(medic instanceof Medic) || !(pacient instanceof Pacient)) {
            throw new IllegalStateException(
                    "Programarea nu are un medic și un pacient valizi."
            );
        }

        verificaCabinet(programare.getCabinetId());

        return programareService.reprogrameazaProgramare(
                programareId,
                intervalNou,
                LocalDateTime.now()
        );
    }

    @Override
    public List<Programare> vizualizeazaProgramari(String token) {
        Utilizator utilizator = solicitantAutentificat(token);
        UUID utilizatorId = utilizator.getId();

        if (utilizator instanceof Administrator) {
            return programareRepository.toate();
        }

        if (utilizator instanceof Pacient) {
            return programareRepository.cautaDupaPacient(utilizatorId);
        }

        if (utilizator instanceof Medic) {
            return programareRepository.cautaDupaMedic(utilizatorId);
        }

        throw new SecurityException("Rol neacceptat.");
    }

    private Utilizator solicitantAutentificat(String token) {
        UUID utilizatorId =
                autentificareService.utilizatorAutentificat(token);

        return utilizatorActiv(utilizatorId);
    }

    private Utilizator utilizatorActiv(UUID id) {
        Objects.requireNonNull(
                id, "ID-ul utilizatorului este obligatoriu."
        );

        Utilizator utilizator = utilizatorRepository.cautaDupaId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu există."
                ));

        if (!utilizator.isActiv()) {
            throw new SecurityException("Contul este dezactivat.");
        }

        return utilizator;
    }

    private Programare gasesteProgramare(UUID id) {
        Objects.requireNonNull(
                id, "ID-ul programării este obligatoriu."
        );

        return programareRepository.cautaDupaId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Programarea nu există."
                ));
    }

    private void verificaCabinet(UUID cabinetId) {
        Objects.requireNonNull(
                cabinetId, "ID-ul cabinetului este obligatoriu."
        );

        if (cabinetRepository.cautaDupaId(cabinetId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Cabinetul nu există."
            );
        }
    }

    private ServiciuMedical serviciuActiv(UUID serviciuId) {
        Objects.requireNonNull(
                serviciuId, "ID-ul serviciului este obligatoriu."
        );

        ServiciuMedical serviciu = serviciuRepository
                .cautaDupaId(serviciuId)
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
                && solicitant.getId().equals(programare.getPacientId());

        if (!administrator && !pacientPropriu) {
            throw new SecurityException(
                    "Nu ai dreptul să modifici această programare."
            );
        }
    }
    @Override
    public Programare reprogrameazaProgramare(
            String token,
            UUID programareId,
            UUID medicNouId,
            UUID cabinetNouId,
            UUID serviciuMedicalNouId,
            LocalDateTime inceputNou
    ) {
        synchronized (programareService) {
            Utilizator solicitant = solicitantAutentificat(token);
            Programare programare = gasesteProgramare(programareId);

            verificaDreptModificare(solicitant, programare);

            Utilizator pacient = utilizatorActiv(
                    programare.getPacientId()
            );

            if (!(pacient instanceof Pacient)) {
                throw new IllegalStateException(
                        "Programarea nu are un pacient valid."
                );
            }

            Utilizator medic = utilizatorActiv(medicNouId);

            if (!(medic instanceof Medic)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un medic."
                );
            }

            verificaCabinet(cabinetNouId);

            ServiciuMedical serviciuNou =
                    serviciuActiv(serviciuMedicalNouId);

            return programareService.reprogrameazaProgramare(
                    programareId,
                    medicNouId,
                    cabinetNouId,
                    serviciuNou,
                    inceputNou,
                    LocalDateTime.now()
            );
        }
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
                                .thenComparing(Medic::getId)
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
                                .thenComparing(Cabinet::getId)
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
                                .thenComparing(ServiciuMedical::getId)
                )
                .toList();
    }

    @Override
    public List<IntervalOrar> intervaleDisponibile(
            String token,
            UUID pacientId,
            UUID medicId,
            UUID cabinetId,
            UUID serviciuMedicalId,
            IntervalOrar perioada
    ) {
        synchronized (programareService) {
            Utilizator solicitant = solicitantAutentificat(token);

            boolean administrator = solicitant instanceof Administrator;
            boolean pacientPropriu = solicitant instanceof Pacient
                    && solicitant.getId().equals(pacientId);

            if (!administrator && !pacientPropriu) {
                throw new SecurityException(
                        "Nu poți căuta intervale pentru acest pacient."
                );
            }

            Utilizator pacient = utilizatorActiv(pacientId);
            Utilizator medic = utilizatorActiv(medicId);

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

            verificaCabinet(cabinetId);
            ServiciuMedical serviciu = serviciuActiv(serviciuMedicalId);

            Objects.requireNonNull(
                    perioada, "Perioada de căutare este obligatorie."
            );

            if (Duration.between(
                    perioada.inceput(), perioada.sfarsit()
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
                        pacientId, medicId, cabinetId, candidat
                )) {
                    rezultat.add(candidat);
                }
            }

            return List.copyOf(rezultat);
        }
    }
}