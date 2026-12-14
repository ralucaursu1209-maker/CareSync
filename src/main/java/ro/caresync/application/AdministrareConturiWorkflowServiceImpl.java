package ro.caresync.application;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ro.caresync.domain.*;
import ro.caresync.services.GeneratorId;
import ro.caresync.services.IParolaService;
import ro.caresync.services.IUtilizatorEntityRepository;

import java.util.Objects;

@Service
@Transactional
public class AdministrareConturiWorkflowServiceImpl
        implements IAdministrareConturiWorkflowService {

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final IParolaService parolaService;
    private final IAutentificareService autentificareService;
    private final GeneratorId generatorId;

    @Autowired
    public AdministrareConturiWorkflowServiceImpl(
            IUtilizatorEntityRepository utilizatorRepository,
            IParolaService parolaService,
            IAutentificareService autentificareService,
            GeneratorId generatorId
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.parolaService = parolaService;
        this.autentificareService = autentificareService;
        this.generatorId = generatorId;
    }

    @Override
    public Pacient creeazaPacient(
            String token,
            String nume,
            String prenume,
            AdresaEmail email,
            String parola,
            String telefon
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Pacient pacient = new Pacient(
                    generatorId.urmatorulId(),
                    nume,
                    prenume,
                    email,
                    parolaService.genereazaHash(parola),
                    telefon
            );

            utilizatorRepository.salveaza(pacient);
            return pacient;
        }
    }

    @Override
    public Medic creeazaMedic(
            String token,
            String nume,
            String prenume,
            AdresaEmail email,
            String parola,
            String specializare
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Medic medic = new Medic(
                    generatorId.urmatorulId(),
                    nume,
                    prenume,
                    email,
                    parolaService.genereazaHash(parola),
                    specializare
            );

            utilizatorRepository.salveaza(medic);
            return medic;
        }
    }

    @Override
    public Administrator creeazaAdministrator(
            String token,
            String nume,
            String prenume,
            AdresaEmail email,
            String parola
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Administrator administrator = new Administrator(
                    generatorId.urmatorulId(),
                    nume,
                    prenume,
                    email,
                    parolaService.genereazaHash(parola)
            );

            utilizatorRepository.salveaza(administrator);
            return administrator;
        }
    }

    @Override
    public void dezactiveazaCont(
            String token,
            Long idUtilizator
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Utilizator utilizator =
                    gasesteUtilizator(idUtilizator);

            if (utilizator instanceof Administrator
                    && utilizator.isActiv()) {

                long administratoriActivi =
                        utilizatorRepository.toate()
                                .stream()
                                .filter(u -> u instanceof Administrator)
                                .filter(Utilizator::isActiv)
                                .count();

                if (administratoriActivi <= 1) {
                    throw new IllegalStateException(
                            "Ultimul administrator activ "
                                    + "nu poate fi dezactivat."
                    );
                }
            }

            utilizator.dezactiveaza();
            utilizatorRepository.salveaza(utilizator);
        }
    }

    @Override
    public Pacient modificaPacient(
            String token,
            Long idPacient,
            String nume,
            String prenume,
            AdresaEmail email,
            String telefon
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Utilizator utilizator =
                    gasesteUtilizator(idPacient);

            if (!(utilizator instanceof Pacient pacient)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un pacient."
                );
            }

            valideazaDate(idPacient, nume, prenume, email);
            verificaText(telefon, "Telefonul");

            pacient.actualizeazaDate(nume, prenume, email);
            pacient.actualizeazaTelefon(telefon);

            utilizatorRepository.salveaza(pacient);
            return pacient;
        }
    }

    @Override
    public Medic modificaMedic(
            String token,
            Long idMedic,
            String nume,
            String prenume,
            AdresaEmail email,
            String specializare
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Utilizator utilizator =
                    gasesteUtilizator(idMedic);

            if (!(utilizator instanceof Medic medic)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un medic."
                );
            }

            valideazaDate(idMedic, nume, prenume, email);
            verificaText(specializare, "Specializarea");

            medic.actualizeazaDate(nume, prenume, email);
            medic.actualizeazaSpecializare(specializare);

            utilizatorRepository.salveaza(medic);
            return medic;
        }
    }

    @Override
    public Administrator modificaAdministrator(
            String token,
            Long idContAdministrator,
            String nume,
            String prenume,
            AdresaEmail email
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Utilizator utilizator =
                    gasesteUtilizator(idContAdministrator);

            if (!(utilizator instanceof Administrator administrator)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un administrator."
                );
            }

            valideazaDate(
                    idContAdministrator,
                    nume,
                    prenume,
                    email
            );

            administrator.actualizeazaDate(nume, prenume, email);

            utilizatorRepository.salveaza(administrator);
            return administrator;
        }
    }

    private void verificaAdministrator(String token) {
        Long idAdministrator =
                autentificareService.utilizatorAutentificat(token);

        Utilizator utilizator =
                gasesteUtilizator(idAdministrator);

        if (!(utilizator instanceof Administrator)
                || !utilizator.isActiv()) {
            throw new SecurityException(
                    "Operația necesită un administrator cu cont activ."
            );
        }
    }

    private Utilizator gasesteUtilizator(Long idUtilizator) {
        Objects.requireNonNull(
                idUtilizator,
                "ID-ul utilizatorului este obligatoriu."
        );

        return utilizatorRepository.cautaDupaId(idUtilizator)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu există."
                ));
    }

    private void valideazaDate(
            Long idUtilizator,
            String nume,
            String prenume,
            AdresaEmail email
    ) {
        verificaText(nume, "Numele");
        verificaText(prenume, "Prenumele");

        Objects.requireNonNull(
                email,
                "Adresa de email este obligatorie."
        );

        boolean emailFolosit = utilizatorRepository.toate()
                .stream()
                .anyMatch(u ->
                        !u.getIdUtilizator().equals(idUtilizator)
                                && u.getEmail().valoare()
                                .equalsIgnoreCase(email.valoare())
                );

        if (emailFolosit) {
            throw new IllegalArgumentException(
                    "Adresa de email este deja folosită."
            );
        }
    }

    private void verificaText(String valoare, String camp) {
        if (valoare == null || valoare.isBlank()) {
            throw new IllegalArgumentException(
                    camp + " trebuie completat."
            );
        }
    }
}