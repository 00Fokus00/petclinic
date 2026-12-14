package ru.petclinic.repository;

import org.springframework.data.repository.Repository;
import ru.petclinic.model.Patient;

import java.util.List;
import java.util.Optional;

/**
 * Хранилище пациентов (Spring Data создаёт реализацию сам). Метода delete нет намеренно: физическое удаление
 * пациентов запрещено, пациента помечают is_deleted = true через save().
 */
public interface PatientRepository extends Repository<Patient, Long> {

    Patient save(Patient patient);

    Optional<Patient> findById(Long id);

    List<Patient> findAll();

    /** Сколько пациентов (включая мягко удалённых) ссылаются на владельца. Запрос строится по имени метода. */
    long countByOwnerId(Long ownerId);
}
