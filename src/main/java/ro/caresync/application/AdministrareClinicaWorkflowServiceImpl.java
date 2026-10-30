package ro.caresync.application;

import org.springframework.stereotype.Service;
import ro.caresync.domain.*;
import ro.caresync.services.*;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;

@Service
public class AdministrareClinicaWorkflowServiceImpl
        implements IAdministrareClinicaWorkflowService {

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final ICabinetEntityRepository cabinetRepository;
    private final IServiciuMedicalEntityRepository serviciuRepository;
    private final IAutentificareService autentificareService;
    private final IDisponibilitateRepository disponibilitateRepository;
    private final IProgramareEntityRepository programareRepository;
    private final IProgramareDomainService programareService;

    public AdministrareClinicaWorkflowServiceImpl(
            IUtilizatorEntityRepository utilizatorRepository,
            ICabinetEntityRepository cabinetRepository,
            IServiciuMedicalEntityRepository serviciuRepository,
            IAutentificareService autentificareService,
            IDisponibilitateRepository disponibilitateRepository,
            IProgramareEntityRepository programareRepository,
            IProgramareDomainService programareService
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.cabinetRepository = cabinetRepository;
        this.serviciuRepository = serviciuRepository;
        this.autentificareService = autentificareService;
        this.disponibilitateRepository = disponibilitateRepository;
        this.programareRepository = programareRepository;
        this.programareService = programareService;
    }

    @Override
    public Cabinet adaugaCabinet(
            String token, String denumire, String locatie
    ) {
        verificaAdministrator(token);

        return cabinetRepository.salveaza(
                new Cabinet(UUID.randomUUID(), denumire, locatie)
        );
    }

    @Override
    public Cabinet modificaCabinet(
            String token,
            UUID cabinetId,
            String denumire,
            String locatie
    ) {
        verificaAdministrator(token);
        Cabinet cabinet = gasesteCabinet(cabinetId);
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

            return serviciuRepository.salveaza(
                    new ServiciuMedical(
                            UUID.randomUUID(),
                            denumire,
                            durataMinute,
                            tarif
                    )
            );
        }
    }

    @Override
    public ServiciuMedical modificaServiciuMedical(
            String token,
            UUID serviciuId,
            String denumire,
            int durataMinute,
            SumaMonetara tarif
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            ServiciuMedical serviciu = gasesteServiciu(serviciuId);
            serviciu.actualizeaza(denumire, durataMinute, tarif);
            return serviciuRepository.salveaza(serviciu);
        }
    }

    @Override
    public void dezactiveazaServiciuMedical(
            String token, UUID serviciuId
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            ServiciuMedical serviciu = gasesteServiciu(serviciuId);
            serviciu.dezactiveaza();
            serviciuRepository.salveaza(serviciu);
        }
    }

    @Override
    public void activeazaServiciuMedical(
            String token, UUID serviciuId
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            ServiciuMedical serviciu = gasesteServiciu(serviciuId);
            serviciu.activeaza();
            serviciuRepository.salveaza(serviciu);
        }
    }

    @Override
    public ProgramLucruMedic adaugaProgramLucru(
            String token,
            UUID medicId,
            UUID cabinetId,
            IntervalOrar interval
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            verificaMedicActiv(medicId);
            gasesteCabinet(cabinetId);

            ProgramLucruMedic program = new ProgramLucruMedic(
                    UUID.randomUUID(), medicId, cabinetId, interval
            );

            verificaSuprapunereProgram(program);

            disponibilitateRepository.salveazaProgramLucru(program);
            return program;
        }
    }

    @Override
    public ProgramLucruMedic modificaProgramLucru(
            String token,
            UUID programId,
            UUID cabinetId,
            IntervalOrar interval
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            Objects.requireNonNull(programId, "Programul este obligatoriu.");

            ProgramLucruMedic existent = disponibilitateRepository
                    .cautaProgramDupaId(programId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Programul de lucru nu există."
                    ));

            verificaMedicActiv(existent.getMedicId());
            gasesteCabinet(cabinetId);

            // Validăm o copie înainte de a modifica obiectul existent.
            ProgramLucruMedic candidat = new ProgramLucruMedic(
                    existent.getId(),
                    existent.getMedicId(),
                    cabinetId,
                    interval
            );

            verificaSuprapunereProgram(candidat);
            verificaAcoperireaProgramarilor(candidat);

            existent.actualizeaza(cabinetId, interval);
            disponibilitateRepository.salveazaProgramLucru(existent);

            return existent;
        }
    }

    @Override
    public PerioadaIndisponibilitate adaugaIndisponibilitateMedic(
            String token,
            UUID medicId,
            IntervalOrar interval,
            String motiv
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            verificaMedicActiv(medicId);

            PerioadaIndisponibilitate perioada =
                    new PerioadaIndisponibilitate(
                            UUID.randomUUID(),
                            medicId,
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
            UUID cabinetId,
            IntervalOrar interval,
            String motiv
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            gasesteCabinet(cabinetId);

            PerioadaIndisponibilitate perioada =
                    new PerioadaIndisponibilitate(
                            UUID.randomUUID(),
                            null,
                            cabinetId,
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
            UUID indisponibilitateId,
            IntervalOrar interval,
            String motiv
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);

            PerioadaIndisponibilitate existenta =
                    gasesteIndisponibilitate(indisponibilitateId);

            PerioadaIndisponibilitate candidat =
                    new PerioadaIndisponibilitate(
                            existenta.getId(),
                            existenta.getMedicId(),
                            existenta.getCabinetId(),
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
            String token, UUID indisponibilitateId
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            gasesteIndisponibilitate(indisponibilitateId);
            disponibilitateRepository.eliminaIndisponibilitate(
                    indisponibilitateId
            );
        }
    }

    private void verificaSuprapunereProgram(ProgramLucruMedic candidat) {
        boolean conflict = disponibilitateRepository.toateProgramele()
                .stream()
                .filter(p -> !p.getId().equals(candidat.getId()))
                .filter(p -> p.getInterval()
                        .seSuprapuneCu(candidat.getInterval()))
                .anyMatch(p ->
                        p.getMedicId().equals(candidat.getMedicId())
                                || p.getCabinetId()
                                .equals(candidat.getCabinetId())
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
                        .filter(p -> !p.getId().equals(candidat.getId()))
                        .toList();

        boolean lasaProgramariNeacoperite = programareRepository.toate()
                .stream()
                .filter(p -> p.getStatus() == StatusProgramare.ACTIVA)
                .filter(p -> p.getMedicId().equals(candidat.getMedicId()))
                .anyMatch(p -> {
                    boolean acoperitDeCandidat =
                            candidat.getCabinetId().equals(p.getCabinetId())
                                    && candidat.contine(p.getInterval());

                    boolean acoperitDeAltProgram = altePrograme.stream()
                            .anyMatch(program ->
                                    program.getMedicId().equals(p.getMedicId())
                                            && program.getCabinetId()
                                            .equals(p.getCabinetId())
                                            && program.contine(p.getInterval())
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
                        p.getMedicId().equals(perioada.getMedicId())
                                || p.getCabinetId()
                                .equals(perioada.getCabinetId())
                );

        if (conflict) {
            throw new IllegalStateException(
                    "Există programări active în perioada selectată. "
                            + "Acestea trebuie anulate sau reprogramate."
            );
        }
    }

    private void verificaAdministrator(String token) {
        UUID utilizatorId =
                autentificareService.utilizatorAutentificat(token);

        Utilizator utilizator = utilizatorRepository
                .cautaDupaId(utilizatorId)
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

    private void verificaMedicActiv(UUID medicId) {
        Objects.requireNonNull(medicId, "Medicul este obligatoriu.");

        Utilizator utilizator = utilizatorRepository
                .cautaDupaId(medicId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Medicul nu există."
                ));

        if (!(utilizator instanceof Medic) || !utilizator.isActiv()) {
            throw new IllegalArgumentException(
                    "Este necesar un medic cu cont activ."
            );
        }
    }

    private Cabinet gasesteCabinet(UUID cabinetId) {
        Objects.requireNonNull(
                cabinetId, "ID-ul cabinetului este obligatoriu."
        );

        return cabinetRepository.cautaDupaId(cabinetId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cabinetul nu există."
                ));
    }

    private ServiciuMedical gasesteServiciu(UUID serviciuId) {
        Objects.requireNonNull(
                serviciuId, "ID-ul serviciului este obligatoriu."
        );

        return serviciuRepository.cautaDupaId(serviciuId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Serviciul medical nu există."
                ));
    }

    private PerioadaIndisponibilitate gasesteIndisponibilitate(UUID id) {
        Objects.requireNonNull(
                id, "ID-ul indisponibilității este obligatoriu."
        );

        return disponibilitateRepository
                .cautaIndisponibilitateDupaId(id)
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
                    perioada, "Perioada este obligatorie."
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
                    .filter(p -> p.getStatus() == StatusProgramare.FINALIZATA)
                    .count();

            return new RaportProgramari(
                    selectate.size(), active, anulate, finalizate
            );
        }
    }

    @Override
    public double gradOcupareCabinet(
            String token,
            UUID cabinetId,
            IntervalOrar perioada
    ) {
        synchronized (programareService) {
            verificaAdministrator(token);
            gasesteCabinet(cabinetId);
            Objects.requireNonNull(
                    perioada, "Perioada este obligatorie."
            );

            List<IntervalOrar> disponibile = new ArrayList<>();

            for (ProgramLucruMedic program :
                    disponibilitateRepository.toateProgramele()) {

                if (!cabinetId.equals(program.getCabinetId())) {
                    continue;
                }

                IntervalOrar parte = intersectie(
                        program.getInterval(), perioada
                );

                if (parte == null) {
                    continue;
                }

                List<IntervalOrar> intervaleMedic =
                        new ArrayList<>(List.of(parte));

                for (PerioadaIndisponibilitate indisponibilitate :
                        disponibilitateRepository
                                .cautaIndisponibilitatiMedic(
                                        program.getMedicId()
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
                            .cautaIndisponibilitatiCabinet(cabinetId)) {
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
                if (!cabinetId.equals(programare.getCabinetId())
                        || programare.getStatus()
                        == StatusProgramare.ANULATA) {
                    continue;
                }

                for (IntervalOrar disponibil : disponibile) {
                    IntervalOrar parte = intersectie(
                            programare.getInterval(), disponibil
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
                ? primul.inceput() : alDoilea.inceput();

        LocalDateTime sfarsit = primul.sfarsit()
                .isBefore(alDoilea.sfarsit())
                ? primul.sfarsit() : alDoilea.sfarsit();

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
                        interval.inceput(), comun.inceput()
                ));
            }

            if (comun.sfarsit().isBefore(interval.sfarsit())) {
                rezultat.add(new IntervalOrar(
                        comun.sfarsit(), interval.sfarsit()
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
                        ? interval.sfarsit() : ultimul.sfarsit();

                rezultat.set(
                        rezultat.size() - 1,
                        new IntervalOrar(ultimul.inceput(), sfarsit)
                );
            }
        }

        return rezultat;
    }

    private double durataSecunde(List<IntervalOrar> intervale) {
        return intervale.stream()
                .mapToDouble(interval -> {
                    Duration durata = Duration.between(
                            interval.inceput(), interval.sfarsit()
                    );

                    return durata.getSeconds()
                            + durata.getNano() / 1_000_000_000.0;
                })
                .sum();
    }
}