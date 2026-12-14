package ru.petclinic.validation;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Ошибки по полям: форма может показать все сразу. */
public final class ValidationResult {

    private final Map<String, String> errors = new LinkedHashMap<>();

    void addError(String field, String message) {
        errors.putIfAbsent(field, message);
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    public boolean hasError(String field) {
        return errors.containsKey(field);
    }

    public Map<String, String> getErrors() {
        return Collections.unmodifiableMap(errors);
    }
}
