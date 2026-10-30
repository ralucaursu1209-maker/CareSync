package ro.caresync.application;

import ro.caresync.domain.AdresaEmail;

import java.util.UUID;

public interface IAutentificareService {

    String autentifica(AdresaEmail email, String parola);

    UUID utilizatorAutentificat(String token);

    void deconecteaza(String token);
}