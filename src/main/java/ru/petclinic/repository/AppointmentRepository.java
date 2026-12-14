package ru.petclinic.repository;

import org.springframework.data.repository.Repository;
import ru.petclinic.model.Appointment;

import java.util.Optional;

/** Хранилище приёмов. */
public interface AppointmentRepository extends Repository<Appointment, Long> {

    Appointment save(Appointment appointment);

    Optional<Appointment> findById(Long id);

    void deleteById(Long id);
}
