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
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdministrareClinicaWorkflowServiceImpl
        implements IAdministrareClinicaWorkflowService {

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final ICabinetEntityRepository cabinetRepository;
    private final IServiciuMedicalEntityRepository serviciuRepository;
    private final IAutentificareService autentificareService;
    private final IDisponibilitateRepository disponibilitateRepository;
    private final IProgramareEntityRepository programareRepository;
    private final IProgramareDomainService programareService;
    private final GeneratorId generatorId;

    @Autowired
    public AdministrareClinicaWorkflowServiceImpl(
            IUtilizatorEntityRepository utilizatorRepository,
            ICabinetEntityRepository cabinetRepository,
            IServiciuMedicalEntityRepository serviciuRepository,
            IAutentificareService autentificareService,
            IDisponibilitateRepository disponibilitateRepository,
            IProgramareEntityRepository programareRepository,
            IProgramareDomainService programareService,
            GeneratorId generatorId
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.cabinetRepository = cabinetRepository;
        this.serviciuRepository = serviciuRepository;
        this.autentificareService = autentificareService;
        this.disponibilitateRepository = disponibilitateRepository;
        this.programareRepository = programareRepository;
        this.programareService = programareService;
        this.generatorId = generatorId;
    }

    @Override
    public Cabinet adaugaCabinet(
            String token,
            String denumire,
            String locatie
    ) {
        verificaAdministrator(token);

        Cabinet cabinet = new Cabinet(
                generatorId.urmatorulId(),
                denumire,
                locatie
        );

        return cabinetRepository.salveaza(cabinet);
    }

    @Override
    public Cabinet modificaCabinet(
            String token,
            Long idCabinet,
            String denumire,
            String locatie
    ) {
        verificaAdministrator(token);

        Cabinet cabinet = gasesteCabinet(idCabinet);
        cabinet.actualizeazaInformatii(denumire, locatie);

        return cabinetRepository.salveaza(cabinet);
    }

    @Override
    public ServiciuMedical adaugaServiciuMedical(
            String token,
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);

            ServiciuMedical serviciu = new ServiciuMedical(
                    generatorId.urmatorulId(),
                    denumire,
                    durataMinute,
                    tarif
            );

            return serviciuRepository.salveaza(serviciu);
        }
    }

    @Override
    public ServiciuMedical modificaServiciuMedical(
            String token,
            Long idServiciuMedical,
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);

            ServiciuMedical serviciu =
                    gasesteServiciu(idServiciuMedical);

            serviciu.actualizeaza(denumire, durataMinute, tarif);

            return serviciuRepository.salveaza(serviciu);
        }
    }

    @Override
    public void dezactiveazaServiciuMedical(
            String token,
            Long idServiciuMedical
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);

            ServiciuMedical serviciu =
                    gasesteServiciu(idServiciuMedical);

            serviciu.dezactiveaza();
            serviciuRepository.salveaza(serviciu);
        }
    }

    @Override
    public void activeazaServiciuMedical(
            String token,
            Long idServiciuMedical
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);

            ServiciuMedical serviciu =
                    gasesteServiciu(idServiciuMedical);

            serviciu.activeaza();
            serviciuRepository.salveaza(serviciu);
        }
    }

    @Override
    public ProgramLucruMedic adaugaProgramLucru(
            String token,
            Long idMedic,
            Long idCabinet,
            IntervalOrar interval
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            verificaMedicActiv(idMedic);
            gasesteCabinet(idCabinet);

            ProgramLucruMedic program = new ProgramLucruMedic(
                    generatorId.urmatorulId(),
                    idMedic,
                    idCabinet,
                    interval
            );

            verificaSuprapunereProgram(program);

            disponibilitateRepository.salveazaProgramLucru(program);

            return program;
        }
    }

    @Override
    public ProgramLucruMedic modificaProgramLucru(
            String token,
            Long idProgramLucru,
            Long idCabinet,
            IntervalOrar interval
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);

            Objects.requireNonNull(
                    idProgramLucru,
                    "Programul este obligatoriu."
            );

            ProgramLucruMedic existent = disponibilitateRepository
                    .cautaProgramDupaId(idProgramLucru)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Programul de lucru nu există."
                    ));

            verificaMedicActiv(existent.getIdMedic());
            gasesteCabinet(idCabinet);

            ProgramLucruMedic candidat = new ProgramLucruMedic(
                    existent.getIdProgramLucru(),
                    existent.getIdMedic(),
                    idCabinet,
                    interval
            );

            verificaSuprapunereProgram(candidat);
            verificaAcoperireaProgramarilor(candidat);

            existent.actualizeaza(idCabinet, interval);
            disponibilitateRepository.salveazaProgramLucru(existent);

            return existent;
        }
    }

    @Override
    public PerioadaIndisponibilitate adaugaIndisponibilitateMedic(
            String token,
            Long idMedic,
            IntervalOrar interval,
            String motiv
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            verificaMedicActiv(idMedic);

            PerioadaIndisponibilitate perioada =
                    new PerioadaIndisponibilitate(
                            generatorId.urmatorulId(),
                            idMedic,
                            null,
                            interval,
                            motiv
                    );

            verificaConflictIndisponibilitate(perioada);
            disponibilitateRepository.salveazaIndisponibilitate(perioada);

            return perioada;
        }
    }

    @Override
    public PerioadaIndisponibilitate adaugaIndisponibilitateCabinet(
            String token,
            Long idCabinet,
            IntervalOrar interval,
            String motiv
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            gasesteCabinet(idCabinet);

            PerioadaIndisponibilitate perioada =
                    new PerioadaIndisponibilitate(
                            generatorId.urmatorulId(),
                            null,
                            idCabinet,
                            interval,
                            motiv
                    );

            verificaConflictIndisponibilitate(perioada);
            disponibilitateRepository.salveazaIndisponibilitate(perioada);

            return perioada;
        }
    }

    @Override
    public PerioadaIndisponibilitate modificaIndisponibilitate(
            String token,
            Long idIndisponibilitate,
            IntervalOrar interval,
            String motiv
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);

            PerioadaIndisponibilitate existenta =
                    gasesteIndisponibilitate(idIndisponibilitate);

            PerioadaIndisponibilitate candidat =
                    new PerioadaIndisponibilitate(
                            existenta.getIdIndisponibilitate(),
                            existenta.getIdMedic(),
                            existenta.getIdCabinet(),
                            interval,
                            motiv
                    );

            verificaConflictIndisponibilitate(candidat);

            existenta.actualizeaza(interval, motiv);
            disponibilitateRepository.salveazaIndisponibilitate(existenta);

            return existenta;
        }
    }

    @Override
    public void eliminaIndisponibilitate(
            String token,
            Long idIndisponibilitate
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            gasesteIndisponibilitate(idIndisponibilitate);

            disponibilitateRepository.eliminaIndisponibilitate(
                    idIndisponibilitate
            );
        }
    }

    private void verificaSuprapunereProgram(
            ProgramLucruMedic candidat
    ) {
        boolean conflict = disponibilitateRepository.toateProgramele()
                .stream()
                .filter(p -> !p.getIdProgramLucru()
                        .equals(candidat.getIdProgramLucru()))
                .filter(p -> p.getInterval()
                        .seSuprapuneCu(candidat.getInterval()))
                .anyMatch(p ->
                        p.getIdMedic().equals(candidat.getIdMedic())
                                || p.getIdCabinet()
                                .equals(candidat.getIdCabinet())
                );

        if (conflict) {
            throw new IllegalStateException(
                    "Medicul sau cabinetul are deja un program "
                            + "de lucru în acest interval."
            );
        }
    }

    private void verificaAcoperireaProgramarilor(
            ProgramLucruMedic candidat
    ) {
        List<ProgramLucruMedic> altePrograme =
                disponibilitateRepository.toateProgramele()
                        .stream()
                        .filter(p -> !p.getIdProgramLucru()
                                .equals(candidat.getIdProgramLucru()))
                        .toList();

        boolean lasaProgramariNeacoperite = programareRepository.toate()
                .stream()
                .filter(p -> p.getStatus() == StatusProgramare.ACTIVA)
                .filter(p -> p.getIdMedic()
                        .equals(candidat.getIdMedic()))
                .anyMatch(p -> {
                    boolean acoperitDeCandidat =
                            candidat.getIdCabinet()
                                    .equals(p.getIdCabinet())
                                    && candidat.contine(p.getInterval());

                    boolean acoperitDeAltProgram = altePrograme.stream()
                            .anyMatch(program ->
                                    program.getIdMedic()
                                            .equals(p.getIdMedic())
                                            && program.getIdCabinet()
                                            .equals(p.getIdCabinet())
                                            && program.contine(
                                            p.getInterval()
                                    )
                            );

                    return !acoperitDeCandidat && !acoperitDeAltProgram;
                });

        if (lasaProgramariNeacoperite) {
            throw new IllegalStateException(
                    "Modificarea ar lăsa programări active "
                            + "în afara programului de lucru."
            );
        }
    }

    private void verificaConflictIndisponibilitate(
            PerioadaIndisponibilitate perioada
    ) {
        boolean conflict = programareRepository.toate()
                .stream()
                .filter(p -> p.getStatus() == StatusProgramare.ACTIVA)
                .filter(p -> p.getInterval()
                        .seSuprapuneCu(perioada.getInterval()))
                .anyMatch(p ->
                        p.getIdMedic().equals(perioada.getIdMedic())
                                || p.getIdCabinet()
                                .equals(perioada.getIdCabinet())
                );

        if (conflict) {
            throw new IllegalStateException(
                    "Există programări active în perioada selectată. "
                            + "Acestea trebuie anulate sau reprogramate."
            );
        }
    }

    private void verificaAdministrator(String token) {
        Long idUtilizator =
                autentificareService.utilizatorAutentificat(token);

        Utilizator utilizator = utilizatorRepository
                .cautaDupaId(idUtilizator)
                .orElseThrow(() -> new SecurityException(
                        "Acces administrativ nepermis."
                ));

        if (!utilizator.isActiv()
                || !(utilizator instanceof Administrator)) {
            throw new SecurityException(
                    "Operația necesită un administrator cu cont activ."
            );
        }
    }

    private void verificaMedicActiv(Long idMedic) {
        Objects.requireNonNull(
                idMedic,
                "Medicul este obligatoriu."
        );

        Utilizator utilizator = utilizatorRepository
                .cautaDupaId(idMedic)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Medicul nu există."
                ));

        if (!(utilizator instanceof Medic) || !utilizator.isActiv()) {
            throw new IllegalArgumentException(
                    "Este necesar un medic cu cont activ."
            );
        }
    }

    private Cabinet gasesteCabinet(Long idCabinet) {
        Objects.requireNonNull(
                idCabinet,
                "ID-ul cabinetului este obligatoriu."
        );

        return cabinetRepository.cautaDupaId(idCabinet)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cabinetul nu există."
                ));
    }

    private ServiciuMedical gasesteServiciu(Long idServiciuMedical) {
        Objects.requireNonNull(
                idServiciuMedical,
                "ID-ul serviciului este obligatoriu."
        );

        return serviciuRepository.cautaDupaId(idServiciuMedical)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Serviciul medical nu există."
                ));
    }

    private PerioadaIndisponibilitate gasesteIndisponibilitate(
            Long idIndisponibilitate
    ) {
        Objects.requireNonNull(
                idIndisponibilitate,
                "ID-ul indisponibilității este obligatoriu."
        );

        return disponibilitateRepository
                .cautaIndisponibilitateDupaId(idIndisponibilitate)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Perioada de indisponibilitate nu există."
                ));
    }

    @Override
    public RaportProgramari raportProgramari(
            String token,
            IntervalOrar perioada
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);

            Objects.requireNonNull(
                    perioada,
                    "Perioada este obligatorie."
            );

            List<Programare> selectate = programareRepository.toate()
                    .stream()
                    .filter(p ->
                            !p.getInterval().inceput()
                                    .isBefore(perioada.inceput())
                                    && p.getInterval().inceput()
                                    .isBefore(perioada.sfarsit())
                    )
                    .toList();

            long active = selectate.stream()
                    .filter(p -> p.getStatus() == StatusProgramare.ACTIVA)
                    .count();

            long anulate = selectate.stream()
                    .filter(p -> p.getStatus() == StatusProgramare.ANULATA)
                    .count();

            long finalizate = selectate.stream()
                    .filter(p -> p.getStatus()
                            == StatusProgramare.FINALIZATA)
                    .count();

            return new RaportProgramari(
                    selectate.size(),
                    active,
                    anulate,
                    finalizate
            );
        }
    }

    @Override
    public double gradOcupareCabinet(
            String token,
            Long idCabinet,
            IntervalOrar perioada
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            gasesteCabinet(idCabinet);

            Objects.requireNonNull(
                    perioada,
                    "Perioada este obligatorie."
            );

            List<IntervalOrar> disponibile = new ArrayList<>();

            for (ProgramLucruMedic program :
                    disponibilitateRepository.toateProgramele()) {

                if (!idCabinet.equals(program.getIdCabinet())) {
                    continue;
                }

                IntervalOrar parte = intersectie(
                        program.getInterval(),
                        perioada
                );

                if (parte == null) {
                    continue;
                }

                List<IntervalOrar> intervaleMedic =
                        new ArrayList<>(List.of(parte));

                for (PerioadaIndisponibilitate indisponibilitate :
                        disponibilitateRepository
                                .cautaIndisponibilitatiMedic(
                                        program.getIdMedic()
                                )) {

                    intervaleMedic = eliminaInterval(
                            intervaleMedic,
                            indisponibilitate.getInterval()
                    );
                }

                disponibile.addAll(intervaleMedic);
            }

            disponibile = unesteIntervale(disponibile);

            for (PerioadaIndisponibilitate indisponibilitate :
                    disponibilitateRepository
                            .cautaIndisponibilitatiCabinet(idCabinet)) {

                disponibile = eliminaInterval(
                        disponibile,
                        indisponibilitate.getInterval()
                );
            }

            double secundeDisponibile = durataSecunde(disponibile);

            if (secundeDisponibile == 0) {
                return 0.0;
            }

            List<IntervalOrar> ocupate = new ArrayList<>();

            for (Programare programare : programareRepository.toate()) {
                if (!idCabinet.equals(programare.getIdCabinet())
                        || programare.getStatus()
                        == StatusProgramare.ANULATA) {
                    continue;
                }

                for (IntervalOrar disponibil : disponibile) {
                    IntervalOrar parte = intersectie(
                            programare.getInterval(),
                            disponibil
                    );

                    if (parte != null) {
                        ocupate.add(parte);
                    }
                }
            }

            double secundeOcupate = durataSecunde(
                    unesteIntervale(ocupate)
            );

            return secundeOcupate / secundeDisponibile * 100.0;
        }
    }

    private IntervalOrar intersectie(
            IntervalOrar primul,
            IntervalOrar alDoilea
    ) {
        LocalDateTime inceput = primul.inceput()
                .isAfter(alDoilea.inceput())
                ? primul.inceput()
                : alDoilea.inceput();

        LocalDateTime sfarsit = primul.sfarsit()
                .isBefore(alDoilea.sfarsit())
                ? primul.sfarsit()
                : alDoilea.sfarsit();

        return inceput.isBefore(sfarsit)
                ? new IntervalOrar(inceput, sfarsit)
                : null;
    }

    private List<IntervalOrar> eliminaInterval(
            List<IntervalOrar> intervale,
            IntervalOrar exclus
    ) {
        List<IntervalOrar> rezultat = new ArrayList<>();

        for (IntervalOrar interval : intervale) {
            IntervalOrar comun = intersectie(interval, exclus);

            if (comun == null) {
                rezultat.add(interval);
                continue;
            }

            if (interval.inceput().isBefore(comun.inceput())) {
                rezultat.add(new IntervalOrar(
                        interval.inceput(),
                        comun.inceput()
                ));
            }

            if (comun.sfarsit().isBefore(interval.sfarsit())) {
                rezultat.add(new IntervalOrar(
                        comun.sfarsit(),
                        interval.sfarsit()
                ));
            }
        }

        return rezultat;
    }

    private List<IntervalOrar> unesteIntervale(
            List<IntervalOrar> intervale
    ) {
        List<IntervalOrar> ordonate = intervale.stream()
                .sorted(Comparator.comparing(IntervalOrar::inceput))
                .toList();

        List<IntervalOrar> rezultat = new ArrayList<>();

        for (IntervalOrar interval : ordonate) {
            if (rezultat.isEmpty()) {
                rezultat.add(interval);
                continue;
            }

            IntervalOrar ultimul = rezultat.getLast();

            if (interval.inceput().isAfter(ultimul.sfarsit())) {
                rezultat.add(interval);
            } else {
                LocalDateTime sfarsit = interval.sfarsit()
                        .isAfter(ultimul.sfarsit())
                        ? interval.sfarsit()
                        : ultimul.sfarsit();

                rezultat.set(
                        rezultat.size() - 1,
                        new IntervalOrar(
                                ultimul.inceput(),
                                sfarsit
                        )
                );
            }
        }

        return rezultat;
    }

    private double durataSecunde(List<IntervalOrar> intervale) {
        return intervale.stream()
                .mapToDouble(interval -> {
                    Duration durata = Duration.between(
                            interval.inceput(),
                            interval.sfarsit()
                    );

                    return durata.getSeconds()
                            + durata.getNano() / 1_000_000_000.0;
                })
                .sum();
    }

}
