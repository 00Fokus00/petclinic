package ru.petclinic.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.petclinic.TestData;
import ru.petclinic.model.Owner;
import ru.petclinic.model.Patient;
import ru.petclinic.validation.OwnerValidator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnerServiceTest {

    private InMemoryOwnerRepository owners;
    private InMemoryPatientRepository patients;
    private OwnerService service;

    @BeforeEach
    void setUp() {
        owners = new InMemoryOwnerRepository();
        patients = new InMemoryPatientRepository();
        service = new OwnerService(owners, patients, new OwnerValidator());
    }

    private Owner storedOwner() {
        return owners.save(TestData.validOwner());
    }

    @Test
    void create_validOwner_isSaved() {
        Owner created = service.create(TestData.validOwner());

        assertTrue(owners.findById(created.getId()).isPresent());
    }

    @Test
    void delete_ownerWithoutPatients_isRemoved() {
        Owner owner = storedOwner();

        service.delete(owner.getId());

        assertFalse(owners.findById(owner.getId()).isPresent());
    }

    @Test
    void delete_ownerWithSoftDeletedPatient_isForbiddenToo() {
        Owner owner = storedOwner();
        Patient deleted = patients.save(TestData.validPatient().setOwnerId(owner.getId()));
        deleted.setDeleted(true);

        assertThrows(BusinessRuleException.class, () -> service.delete(owner.getId()));
    }

    @Test
    void delete_unknownOwner_throwsNotFound() {
        assertThrows(NotFoundException.class, () -> service.delete(999L));
    }

    @Test
    void update_changesOwnerData() {
        Owner stored = storedOwner();

        Owner updated = service.update(stored.getId(), TestData.validOwner().setFullName("Петров Пётр"));

        assertEquals("Петров Пётр", owners.findById(stored.getId()).orElseThrow().getFullName());
    }
}
