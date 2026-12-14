package ru.petclinic.service;

import ru.petclinic.model.Appointment;
import ru.petclinic.repository.AppointmentRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Fake: приёмы в памяти. */
class InMemoryAppointmentRepository implements AppointmentRepository {

    private final Map<Long, Appointment> storage = new LinkedHashMap<>();
    private long sequence = 0;

    @Override
    public Appointment save(Appointment appointment) {
        if (appointment.getId() == null) {
            appointment.setId(++sequence);
        }
        storage.put(appointment.getId(), appointment);
        return appointment;
    }

    @Override
    public Optional<Appointment> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}
