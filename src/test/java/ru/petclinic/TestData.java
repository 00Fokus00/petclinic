package ru.petclinic;

import ru.petclinic.model.Appointment;
import ru.petclinic.model.AppointmentStatus;
import ru.petclinic.model.Owner;
import ru.petclinic.model.Patient;
import ru.petclinic.model.Species;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Object Mother: готовые валидные объекты. Тест меняет только то поле, которое проверяет. */
public final class TestData {

    private TestData() {
    }

    public static Owner validOwner() {
        return new Owner()
                .setFullName("Иванов Иван Иванович")
                .setPhone("+7 (900) 123-45-67")
                .setEmail("ivanov@example.com");
    }

    public static Patient validPatient() {
        return new Patient()
                .setName("Барсик")
                .setSpecies(Species.CAT)
                .setBreed("Сиамская")
                .setBirthDate(LocalDate.of(2020, 5, 17))
                .setOwnerId(1L)
                .setCreatedAt(LocalDateTime.of(2026, 1, 10, 9, 0));
    }

    public static Appointment validAppointment() {
        return new Appointment()
                .setPatientId(1L)
                .setVetLogin("vet1")
                .setVisitAt(LocalDateTime.of(2026, 11, 20, 14, 0))
                .setStatus(AppointmentStatus.PLANNED)
                .setComplaints("Вялость")
                .setCost(new BigDecimal("1500.00"));
    }
}
