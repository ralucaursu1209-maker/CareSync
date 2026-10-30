package ro.caresync.application;

import org.springframework.stereotype.Service;
import ro.caresync.domain.*;
import ro.caresync.services.IParolaService;
import ro.caresync.services.IUtilizatorEntityRepository;

import java.util.Objects;
import java.util.UUID;

@Service
public class AdministrareConturiWorkflowServiceImpl
        implements IAdministrareConturiWorkflowService {

    private final IUtilizatorEntityRepository utilizatorRepository;
    private final IParolaService parolaService;
    private final IAutentificareService autentificareService;

    public AdministrareConturiWorkflowServiceImpl(
            IUtilizatorEntityRepository utilizatorRepository,
            IParolaService parolaService,
            IAutentificareService autentificareService
    ) {
        this.utilizatorRepository = utilizatorRepository;
        this.parolaService = parolaService;
        this.autentificareService = autentificareService;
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
                    UUID.randomUUID(),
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
                    UUID.randomUUID(),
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
                    UUID.randomUUID(),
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
            UUID utilizatorId
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);
            Utilizator utilizator = gasesteUtilizator(utilizatorId);

            if (utilizator instanceof Administrator
                    && utilizator.isActiv()) {
                long administratoriActivi = utilizatorRepository.toate()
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
            UUID pacientId,
            String nume,
            String prenume,
            AdresaEmail email,
            String telefon
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Utilizator utilizator = gasesteUtilizator(pacientId);

            if (!(utilizator instanceof Pacient pacient)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un pacient."
                );
            }

            valideazaDate(pacientId, nume, prenume, email);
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
            UUID medicId,
            String nume,
            String prenume,
            AdresaEmail email,
            String specializare
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Utilizator utilizator = gasesteUtilizator(medicId);

            if (!(utilizator instanceof Medic medic)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un medic."
                );
            }

            valideazaDate(medicId, nume, prenume, email);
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
            UUID contAdministratorId,
            String nume,
            String prenume,
            AdresaEmail email
    ) {
        synchronized (utilizatorRepository) {
            verificaAdministrator(token);

            Utilizator utilizator =
                    gasesteUtilizator(contAdministratorId);

            if (!(utilizator instanceof Administrator administrator)) {
                throw new IllegalArgumentException(
                        "Contul selectat nu este un administrator."
                );
            }

            valideazaDate(contAdministratorId, nume, prenume, email);

            administrator.actualizeazaDate(nume, prenume, email);

            utilizatorRepository.salveaza(administrator);
            return administrator;
        }
    }

    private void verificaAdministrator(String token) {
        UUID administratorId =
                autentificareService.utilizatorAutentificat(token);

        Utilizator utilizator = gasesteUtilizator(administratorId);

        if (!(utilizator instanceof Administrator)
                || !utilizator.isActiv()) {
            throw new SecurityException(
                    "Operația necesită un administrator cu cont activ."
            );
        }
    }

    private Utilizator gasesteUtilizator(UUID utilizatorId) {
        Objects.requireNonNull(
                utilizatorId, "ID-ul utilizatorului este obligatoriu."
        );

        return utilizatorRepository.cautaDupaId(utilizatorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilizatorul nu există."
                ));
    }

    private void valideazaDate(
            UUID utilizatorId,
            String nume,
            String prenume,
            AdresaEmail email
    ) {
        verificaText(nume, "Numele");
        verificaText(prenume, "Prenumele");

        Objects.requireNonNull(
                email, "Adresa de email este obligatorie."
        );

        boolean emailFolosit = utilizatorRepository.toate()
                .stream()
                .anyMatch(u ->
                        !u.getId().equals(utilizatorId)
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