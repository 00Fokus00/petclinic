package ru.petclinic.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.petclinic.TestData;
import ru.petclinic.model.Appointment;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentValidatorTest {

    private final AppointmentValidator validator = new AppointmentValidator();

    @Test
    void validAppointment_isValid() {
        Appointment appointment = TestData.validAppointment();

        ValidationResult result = validator.validate(appointment);

        assertTrue(result.isValid());
    }

    @Test
    void patientNull_isInvalid() {
        Appointment appointment = TestData.validAppointment().setPatientId(null);

        ValidationResult result = validator.validate(appointment);

        assertTrue(result.hasError("patientId"));
    }

    @Test
    void visitAtNull_isInvalid() {
        Appointment appointment = TestData.validAppointment().setVisitAt(null);

        ValidationResult result = validator.validate(appointment);

        assertTrue(result.hasError("visitAt"));
    }

    @Test
    void complaints1001Chars_isInvalid() {
        Appointment appointment = TestData.validAppointment().setComplaints("ж".repeat(1001));

        ValidationResult result = validator.validate(appointment);

        assertTrue(result.hasError("complaints"));
    }

    @Test
    void diagnosis501Chars_isInvalid() {
        Appointment appointment = TestData.validAppointment().setDiagnosis("д".repeat(501));

        ValidationResult result = validator.validate(appointment);

        assertTrue(result.hasError("diagnosis"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "1000000.00", "10.005"})
    void costOutOfRangeOrTooPrecise_isInvalid(String cost) {
        Appointment appointment = TestData.validAppointment().setCost(new BigDecimal(cost));

        ValidationResult result = validator.validate(appointment);

        assertTrue(result.hasError("cost"));
    }

    @Test
    void maximumCost_isValid() {
        Appointment appointment = TestData.validAppointment().setCost(new BigDecimal("999999.99"));

        ValidationResult result = validator.validate(appointment);

        assertFalse(result.hasError("cost"));
    }
}
