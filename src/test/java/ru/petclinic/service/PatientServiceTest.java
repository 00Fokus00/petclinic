package ru.petclinic.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.petclinic.TestData;
import ru.petclinic.model.Patient;
import ru.petclinic.model.Role;
import ru.petclinic.validation.PatientValidator;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientServiceTest {

    private InMemoryPatientRepository repository;
    private PatientService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-16T10:00:00Z"), ZoneOffset.UTC);
        repository = new InMemoryPatientRepository();
        service = new PatientService(repository, new PatientValidator(clock), clock);
    }

    private Patient storedPatient() {
        return repository.save(TestData.validPatient());
    }

    @Test
    void create_validPatient_isSaved() {
        Patient created = service.create(TestData.validPatient());

        assertTrue(repository.findById(created.getId()).isPresent());
    }

    @Test
    void create_invalidPatient_throwsValidationException() {
        Patient invalid = TestData.validPatient().setName("");

        assertThrows(ValidationException.class, () -> service.create(invalid));
    }

    @Test
    void create_setsRegistrationDateFromClock() {
        Patient created = service.create(TestData.validPatient().setCreatedAt(null));

        assertEquals(LocalDateTime.of(2026, 11, 16, 10, 0), created.getCreatedAt());
    }

    @Test
    void delete_isSoft_recordStaysWithDeletedFlag() {
        Patient stored = storedPatient();

        service.delete(stored.getId());

        assertTrue(repository.findById(stored.getId()).orElseThrow().isDeleted());
    }

    @Test
    void restore_byAdmin_clearsDeletedFlag() {
        Patient stored = storedPatient();
        service.delete(stored.getId());

        service.restore(stored.getId(), Role.ADMIN);

        assertFalse(repository.findById(stored.getId()).orElseThrow().isDeleted());
    }

    @Test
    void restore_byVet_isDenied() {
        Patient stored = storedPatient();
        service.delete(stored.getId());

        assertThrows(AccessDeniedException.class, () -> service.restore(stored.getId(), Role.VET));
    }

    @Test
    void update_changesFormFields_butKeepsDeletedFlagAndRegistrationDate() {
        Patient stored = storedPatient();
        service.delete(stored.getId());

        Patient updated = service.update(stored.getId(), TestData.validPatient().setName("Васька"));

        assertEquals("Васька", updated.getName());
        assertTrue(updated.isDeleted());
        assertEquals(stored.getCreatedAt(), updated.getCreatedAt());
    }

    @Test
    void update_invalidPatient_throwsValidationException() {
        Patient stored = storedPatient();

        assertThrows(ValidationException.class,
                () -> service.update(stored.getId(), TestData.validPatient().setName("")));
    }
}
