package ru.petclinic.repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.Repository;
import ru.petclinic.model.Appointment;

/** Фильтрация и страницы списка приёмов. */
public interface AppointmentSearchRepository
        extends Repository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {
}
