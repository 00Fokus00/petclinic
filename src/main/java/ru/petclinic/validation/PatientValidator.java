package ru.petclinic.validation;

import ru.petclinic.model.Patient;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Правила для пациента: кличка 1-50 символов, вид обязателен, порода до 50,
 * дата рождения не позже сегодня, владелец обязателен.
 * Сегодняшняя дата берётся из Clock, чтобы проверку можно было тестировать.
 */
@Component
@RequiredArgsConstructor
public class PatientValidator {

    private final Clock clock;

    public ValidationResult validate(Patient patient) {
        ValidationResult result = new ValidationResult();

        String name = patient.getName();
        if (name == null || name.isBlank() || name.length() > 50) {
            result.addError("name", "Кличка обязательна, от 1 до 50 символов");
        }
        if (patient.getSpecies() == null) {
            result.addError("species", "Вид животного обязателен");
        }
        if (patient.getBreed() != null && patient.getBreed().length() > 50) {
            result.addError("breed", "Порода: не более 50 символов");
        }
        LocalDate birthDate = patient.getBirthDate();
        if (birthDate != null && birthDate.isAfter(LocalDate.now(clock))) {
            result.addError("birthDate", "Дата рождения не может быть в будущем");
        }
        if (patient.getOwnerId() == null) {
            result.addError("ownerId", "Не указан владелец");
        }
        return result;
    }
}
