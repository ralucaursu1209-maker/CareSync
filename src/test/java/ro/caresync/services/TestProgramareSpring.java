package ro.caresync.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class TestProgramareSpring {

    @Autowired
    private IProgramareDomainService service;

    @Autowired
    private IProgramareEntityRepository repository;

    @Autowired
    private IProgramareEntityFactory factory;

    @Autowired
    private IDisponibilitateRepository disponibilitateRepository;

    @Test
    void springConecteazaComponentele() {
        assertNotNull(service);
        assertNotNull(repository);
        assertNotNull(factory);
        assertNotNull(disponibilitateRepository);
    }
}