package ro.caresync.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;
import java.util.regex.Pattern;

@Embeddable
public record AdresaEmail(

        @NotBlank
        @Email
        @Column(name = "email", nullable = false, unique = true)
        String valoare

) {

    private static final Pattern FORMAT =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public AdresaEmail {
        Objects.requireNonNull(
                valoare,
                "Adresa de email este obligatorie."
        );

        valoare = valoare.strip();

        if (!FORMAT.matcher(valoare).matches()) {
            throw new IllegalArgumentException(
                    "Adresa de email nu are un format valid."
            );
        }
    }
}