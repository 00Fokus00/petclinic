package ru.petclinic.validation;

import ru.petclinic.model.Owner;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/** Правила для владельца: ФИО 2-100 символов, телефон +7 (XXX) XXX-XX-XX, email необязателен. */
@Component
public class OwnerValidator {

    private static final Pattern PHONE = Pattern.compile("^\\+7 \\(\\d{3}\\) \\d{3}-\\d{2}-\\d{2}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public ValidationResult validate(Owner owner) {
        ValidationResult result = new ValidationResult();

        String fullName = owner.getFullName();
        if (fullName == null || fullName.strip().length() < 2 || fullName.length() > 100) {
            result.addError("fullName", "ФИО обязательно, от 2 до 100 символов");
        }
        if (owner.getPhone() == null || !PHONE.matcher(owner.getPhone()).matches()) {
            result.addError("phone", "Телефон обязателен, формат +7 (XXX) XXX-XX-XX");
        }
        if (owner.getEmail() != null && !owner.getEmail().isEmpty() && !EMAIL.matcher(owner.getEmail()).matches()) {
            result.addError("email", "Некорректный email");
        }
        return result;
    }
}
