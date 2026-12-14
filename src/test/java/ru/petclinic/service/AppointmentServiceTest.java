package ru.petclinic.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.petclinic.TestData;
import ru.petclinic.model.Appointment;
import ru.petclinic.model.AppointmentStatus;
import ru.petclinic.model.Role;
import ru.petclinic.validation.AppointmentValidator;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentServiceTest {

    private InMemoryAppointmentRepository appointments;
    private AppointmentService service;

    @BeforeEach
    void setUp() {
        InMemoryPatientRepository patients = new InMemoryPatientRepository();
        patients.save(TestData.validPatient());
        InMemoryUserRepository users = new InMemoryUserRepository()
                .add("vet1", Role.VET).add("vet2", Role.VET).add("admin", Role.ADMIN);
        appointments = new InMemoryAppointmentRepository();
        service = new AppointmentService(appointments, patients, users, new AppointmentValidator());
    }

    private Appointment stored() {
        return appointments.save(TestData.validAppointment());
    }

    @Test
    void create_validAppointment_isSaved() {
        Appointment created = service.create(TestData.validAppointment());

        assertTrue(appointments.findById(created.getId()).isPresent());
    }

    @Test
    void create_unknownPatient_throwsNotFound() {
        Appointment appointment = TestData.validAppointment().setPatientId(999L);

        assertThrows(NotFoundException.class, () -> service.create(appointment));
    }

    @Test
    void create_vetLoginOfAdministrator_isRejected() {
        Appointment appointment = TestData.validAppointment().setVetLogin("admin");

        assertThrows(BusinessRuleException.class, () -> service.create(appointment));
    }

    @Test
    void update_byAdmin_changesVisitTime() {
        Appointment stored = stored();
        LocalDateTime newTime = LocalDateTime.of(2026, 12, 1, 9, 30);

        service.update(stored.getId(), TestData.validAppointment().setVisitAt(newTime), "admin", Role.ADMIN);

        assertEquals(newTime, appointments.findById(stored.getId()).orElseThrow().getVisitAt());
    }

    @Test
    void update_byVet_changesMedicalDataButNotVisitTime() {
        Appointment stored = stored();
        LocalDateTime original = stored.getVisitAt();
        Appointment input = TestData.validAppointment().setVisitAt(original.plusDays(5))
                .setStatus(AppointmentStatus.DONE).setDiagnosis("Гастрит");

        service.update(stored.getId(), input, "vet1", Role.VET);

        Appointment result = appointments.findById(stored.getId()).orElseThrow();
        assertEquals(original, result.getVisitAt());
        assertEquals("Гастрит", result.getDiagnosis());
    }

    @Test
    void update_byAnotherVet_isDenied() {
        Appointment stored = stored();

        assertThrows(AccessDeniedException.class,
                () -> service.update(stored.getId(), TestData.validAppointment(), "vet2", Role.VET));
    }

    @Test
    void delete_removesAppointment() {
        Appointment stored = stored();

        service.delete(stored.getId());

        assertFalse(appointments.findById(stored.getId()).isPresent());
    }
}
