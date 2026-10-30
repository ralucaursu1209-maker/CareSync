package ro.caresync.domain;

import java.util.Objects;
import java.util.regex.Pattern;

public record AdresaEmail(String valoare) {

    private static final Pattern FORMAT =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public AdresaEmail {
        Objects.requireNonNull(valoare, "Adresa de email este obligatorie.");

        valoare = valoare.strip();

        if (!FORMAT.matcher(valoare).matches()) {
            throw new IllegalArgumentException(
                    "Adresa de email nu are un format valid."
            );
        }
    }
}