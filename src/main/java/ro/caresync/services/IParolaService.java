package ro.caresync.services;

public interface IParolaService {

    String genereazaHash(String parola);

    boolean verifica(String parola, String hashSalvat);
}