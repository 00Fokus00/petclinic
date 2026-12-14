package ru.petclinic.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.petclinic.TestData;
import ru.petclinic.model.Owner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnerValidatorTest {

    private final OwnerValidator validator = new OwnerValidator();

    @Test
    void validOwner_isValid() {
        Owner owner = TestData.validOwner();

        ValidationResult result = validator.validate(owner);

        assertTrue(result.isValid());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 101})
    void fullNameLengthOutOfBounds_isInvalid(int length) {
        Owner owner = TestData.validOwner().setFullName("а".repeat(length));

        ValidationResult result = validator.validate(owner);

        assertTrue(result.hasError("fullName"));
    }

    @Test
    void fullNameOfOnlySpaces_isInvalid() {
        Owner owner = TestData.validOwner().setFullName("    ");

        ValidationResult result = validator.validate(owner);

        assertTrue(result.hasError("fullName"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"89001234567", "+7 (900) 123-45-6", "8 (900) 123-45-67"})
    void phoneNotMatchingMask_isInvalid(String phone) {
        Owner owner = TestData.validOwner().setPhone(phone);

        ValidationResult result = validator.validate(owner);

        assertTrue(result.hasError("phone"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"not-an-email", "a@b"})
    void malformedEmail_isInvalid(String email) {
        Owner owner = TestData.validOwner().setEmail(email);

        ValidationResult result = validator.validate(owner);

        assertTrue(result.hasError("email"));
    }

    @Test
    void severalBrokenFields_areAllReported() {
        Owner owner = TestData.validOwner().setFullName("И").setPhone("123").setEmail("x");

        ValidationResult result = validator.validate(owner);

        assertTrue(result.hasError("fullName") && result.hasError("phone") && result.hasError("email"));
    }
}
