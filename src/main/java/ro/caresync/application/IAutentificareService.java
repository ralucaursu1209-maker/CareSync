package ro.caresync.application;

import ro.caresync.domain.AdresaEmail;

public interface IAutentificareService {

    String autentifica(AdresaEmail email, String parola);

    Long utilizatorAutentificat(String token);

    void deconecteaza(String token);
}