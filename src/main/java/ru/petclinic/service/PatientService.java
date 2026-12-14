package ru.petclinic.service;

import ru.petclinic.model.Patient;
import ru.petclinic.model.Role;
import ru.petclinic.repository.PatientRepository;
import ru.petclinic.validation.PatientValidator;
import ru.petclinic.validation.ValidationResult;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** Операции с пациентами: ввод, мягкое удаление, восстановление (только администратор). */
@Service
@Transactional
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository repository;
    private final PatientValidator validator;
    private final Clock clock;

    public Patient create(Patient patient) {
        ValidationResult result = validator.validate(patient);
        if (!result.isValid()) {
            throw new ValidationException(result);
        }
        patient.setId(null);
        patient.setDeleted(false);
        patient.setCreatedAt(LocalDateTime.now(clock));
        return repository.save(patient);
    }

    /** Изменение: меняются поля формы, а признак удаления и дата регистрации остаются прежними. */
    public Patient update(long id, Patient input) {
        ValidationResult result = validator.validate(input);
        if (!result.isValid()) {
            throw new ValidationException(result);
        }
        Patient stored = find(id);
        stored.setName(input.getName()).setSpecies(input.getSpecies()).setBreed(input.getBreed())
                .setBirthDate(input.getBirthDate()).setSex(input.getSex()).setNeutered(input.isNeutered())
                .setOwnerId(input.getOwnerId());
        return repository.save(stored);
    }

    @Transactional(readOnly = true)
    public Patient get(long id) {
        return find(id);
    }

    /** Пациенты без признака удаления по алфавиту: для выбора в форме приёма. */
    @Transactional(readOnly = true)
    public List<Patient> listActive() {
        return repository.findAll().stream().filter(p -> !p.isDeleted())
                .sorted(Comparator.comparing(Patient::getName, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    /** Мягкое удаление: запись остаётся, меняется только флаг. */
    public void delete(long id) {
        Patient patient = find(id);
        patient.setDeleted(true);
        repository.save(patient);
    }

    public void restore(long id, Role role) {
        if (role != Role.ADMIN) {
            throw new AccessDeniedException("Восстановление пациента доступно только администратору");
        }
        Patient patient = find(id);
        patient.setDeleted(false);
        repository.save(patient);
    }

    private Patient find(long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Пациент", id));
    }
}
