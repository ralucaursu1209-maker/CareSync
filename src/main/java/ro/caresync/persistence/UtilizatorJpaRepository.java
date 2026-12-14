package ro.caresync.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.caresync.domain.Utilizator;

import java.util.Optional;

public interface UtilizatorJpaRepository
        extends JpaRepository<Utilizator, Long> {

    @Query("""
            SELECT u
            FROM Utilizator u
            WHERE LOWER(u.email.valoare) = LOWER(:email)
            """)
    Optional<Utilizator> cautaDupaEmail(
            @Param("email") String email
    );

    @Query("""
            SELECT COUNT(u) > 0
            FROM Utilizator u
            WHERE LOWER(u.email.valoare) = LOWER(:email)
            AND u.idUtilizator <> :idUtilizator
            """)
    boolean existaEmailLaAltUtilizator(
            @Param("email") String email,
            @Param("idUtilizator") Long idUtilizator
    );
}