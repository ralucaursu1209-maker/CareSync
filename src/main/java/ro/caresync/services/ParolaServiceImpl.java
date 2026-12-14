package ro.caresync.services;

import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Service
public class ParolaServiceImpl implements IParolaService {

    private static final int ITERATII = 600_000;
    private static final int LUNGIME_HASH = 256;
    private static final int LUNGIME_SALT = 16;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String genereazaHash(String parola) {
        if (parola == null || parola.length() < 8
                || parola.length() > 1024 || parola.isBlank()) {
            throw new IllegalArgumentException(
                    "Parola trebuie să aibă între 8 și 1024 de caractere "
                            + "și să nu fie formată doar din spații."
            );
        }

        byte[] salt = new byte[LUNGIME_SALT];
        random.nextBytes(salt);

        byte[] hash = calculeaza(parola, salt);

        return "pbkdf2-sha256$"
                + ITERATII + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    @Override
    public boolean verifica(String parola, String hashSalvat) {
        if (parola == null || parola.length() > 1024
                || hashSalvat == null || hashSalvat.length() > 256) {
            return false;
        }

        String[] parti = hashSalvat.split("\\$", -1);

        if (parti.length != 4
                || !"pbkdf2-sha256".equals(parti[0])
                || !Integer.toString(ITERATII).equals(parti[1])) {
            return false;
        }

        byte[] salt;
        byte[] hashAsteptat;

        try {
            salt = Base64.getDecoder().decode(parti[2]);
            hashAsteptat = Base64.getDecoder().decode(parti[3]);
        } catch (IllegalArgumentException exceptie) {
            return false;
        }

        if (salt.length != LUNGIME_SALT
                || hashAsteptat.length != LUNGIME_HASH / 8) {
            return false;
        }

        byte[] hashCalculat = calculeaza(parola, salt);

        try {
            return MessageDigest.isEqual(hashAsteptat, hashCalculat);
        } finally {
            Arrays.fill(hashCalculat, (byte) 0);
        }
    }

    private byte[] calculeaza(String parola, byte[] salt) {
        char[] caractere = parola.toCharArray();

        PBEKeySpec specificatie = new PBEKeySpec(
                caractere,
                salt,
                ITERATII,
                LUNGIME_HASH
        );

        try {
            SecretKeyFactory fabrica =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return fabrica.generateSecret(specificatie).getEncoded();

        } catch (GeneralSecurityException exceptie) {
            throw new IllegalStateException(
                    "Hash-ul parolei nu a putut fi calculat.",
                    exceptie
            );
        } finally {
            specificatie.clearPassword();
            Arrays.fill(caractere, '\0');
        }
    }
}