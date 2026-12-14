package ru.petclinic.validation;

import org.springframework.stereotype.Component;
import ru.petclinic.model.Appointment;

import java.math.BigDecimal;

/**
 * Правила для приёма: пациент, врач, дата и время и статус обязательны; жалобы до 1000 символов, диагноз до 500;
 * стоимость (необязательна) от 0.00 до 999 999.99 не более чем с двумя знаками после запятой.
 */
@Component
public class AppointmentValidator {

    private static final BigDecimal MAX_COST = new BigDecimal("999999.99");

    public ValidationResult validate(Appointment appointment) {
        ValidationResult result = new ValidationResult();

        if (appointment.getPatientId() == null) {
            result.addError("patientId", "Не указан пациент");
        }
        if (appointment.getVetLogin() == null || appointment.getVetLogin().isBlank()) {
            result.addError("vetLogin", "Не указан врач");
        }
        if (appointment.getVisitAt() == null) {
            result.addError("visitAt", "Дата и время приема обязательны");
        }
        if (appointment.getStatus() == null) {
            result.addError("status", "Не указан статус");
        }
        if (appointment.getComplaints() != null && appointment.getComplaints().length() > 1000) {
            result.addError("complaints", "Жалобы: не более 1000 символов");
        }
        if (appointment.getDiagnosis() != null && appointment.getDiagnosis().length() > 500) {
            result.addError("diagnosis", "Диагноз: не более 500 символов");
        }
        BigDecimal cost = appointment.getCost();
        if (cost != null && (cost.signum() < 0 || cost.compareTo(MAX_COST) > 0
                || cost.stripTrailingZeros().scale() > 2)) {
            result.addError("cost", "Стоимость: от 0.00 до 999 999.99, не более двух знаков после запятой");
        }
        return result;
    }
}
