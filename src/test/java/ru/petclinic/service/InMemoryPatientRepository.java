package ru.petclinic.service;

import ru.petclinic.model.Patient;
import ru.petclinic.repository.PatientRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Fake: рабочий репозиторий в памяти. Тесты не зависят от БД и остаются быстрыми. */
class InMemoryPatientRepository implements PatientRepository {

    private final Map<Long, Patient> storage = new LinkedHashMap<>();
    private long sequence = 0;

    @Override
    public Patient save(Patient patient) {
        if (patient.getId() == null) {
            patient.setId(++sequence);
        }
        storage.put(patient.getId(), patient);
        return patient;
    }

    @Override
    public Optional<Patient> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Patient> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public long countByOwnerId(Long ownerId) {
        return storage.values().stream().filter(p -> p.getOwnerId().equals(ownerId)).count();
    }
}
