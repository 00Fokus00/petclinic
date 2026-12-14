package ru.petclinic.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import ru.petclinic.TestData;
import ru.petclinic.model.Owner;
import ru.petclinic.model.Patient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Интеграционный тест Spring Data на реальном PostgreSQL.
 * Каждый тест выполняется в транзакции, которая откатывается,
 * поэтому демо-данные не страдают.
 */
@DataJpaTest(properties = "spring.sql.init.mode=always")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class RepositoriesIntegrationTest {

    @Autowired
    private OwnerRepository owners;
    @Autowired
    private PatientRepository patients;
    @Autowired
    private TestEntityManager em;

    private Owner owner;

    @BeforeEach
    void setUp() {
        owner = owners.save(TestData.validOwner());
    }

    @Test
    void softDeletedPatient_isReadBackFromPostgresWithFlag() {
        Patient saved = patients.save(TestData.validPatient().setOwnerId(owner.getId()));
        saved.setDeleted(true);
        patients.save(saved);
        em.flush();
        em.clear();

        Patient loaded = patients.findById(saved.getId()).orElseThrow();

        assertTrue(loaded.isDeleted());
    }

    @Test
    void countByOwnerId_countsAllPatientsOfOwner() {
        patients.save(TestData.validPatient().setOwnerId(owner.getId()));
        patients.save(TestData.validPatient().setOwnerId(owner.getId()).setDeleted(true));
        em.flush();

        assertEquals(2, patients.countByOwnerId(owner.getId()));
    }

    @Test
    void findAllByOrderByFullNameAsc_returnsOwnersSortedByName() {
        owners.save(TestData.validOwner().setFullName("Яковлев Яков").setPhone("+7 (999) 000-00-01"));
        owners.save(TestData.validOwner().setFullName("Аськин Антон").setPhone("+7 (999) 000-00-02"));
        em.flush();

        List<String> names = owners.findAllByOrderByFullNameAsc().stream().map(Owner::getFullName).toList();

        assertEquals(names.stream().sorted().toList(), names);
    }
}
