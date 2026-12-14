package ru.petclinic.service;

import lombok.Getter;
import ru.petclinic.validation.ValidationResult;

/** Данные не прошли валидацию и в БД не попадают. */
public class ValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    @Getter
    private final transient ValidationResult result;

    public ValidationException(ValidationResult result) {
        super("Ошибки валидации: " + result.getErrors().keySet());
        this.result = result;
    }
}
