package ru.petclinic.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.petclinic.TestData;
import ru.petclinic.model.Patient;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientValidatorTest {

    /** «Сегодня» зафиксировано, поэтому тесты повторяемы в любой день. */
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 16);

    private PatientValidator validator;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-16T10:00:00Z"), ZoneOffset.UTC);
        validator = new PatientValidator(clock);
    }

    @Test
    void validPatient_isValid() {
        Patient patient = TestData.validPatient();

        ValidationResult result = validator.validate(patient);

        assertTrue(result.isValid());
    }

    @Test
    void blankName_isInvalid() {
        Patient patient = TestData.validPatient().setName("   ");

        ValidationResult result = validator.validate(patient);

        assertTrue(result.hasError("name"));
    }

    @Test
    void name51Chars_isInvalid() {
        Patient patient = TestData.validPatient().setName("б".repeat(51));

        ValidationResult result = validator.validate(patient);

        assertTrue(result.hasError("name"));
    }

    @Test
    void speciesNull_isInvalid() {
        Patient patient = TestData.validPatient().setSpecies(null);

        ValidationResult result = validator.validate(patient);

        assertTrue(result.hasError("species"));
    }

    @Test
    void birthDateToday_isValid() {
        Patient patient = TestData.validPatient().setBirthDate(TODAY);

        ValidationResult result = validator.validate(patient);

        assertFalse(result.hasError("birthDate"));
    }

    @Test
    void birthDateInFuture_isInvalid() {
        Patient patient = TestData.validPatient().setBirthDate(TODAY.plusDays(1));

        ValidationResult result = validator.validate(patient);

        assertTrue(result.hasError("birthDate"));
    }

    @Test
    void ownerIdNull_isInvalid() {
        Patient patient = TestData.validPatient().setOwnerId(null);

        ValidationResult result = validator.validate(patient);

        assertTrue(result.hasError("ownerId"));
    }
}
