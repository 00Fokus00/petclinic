package ru.petclinic.service;

import ru.petclinic.model.Owner;
import ru.petclinic.repository.OwnerRepository;
import ru.petclinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.petclinic.validation.OwnerValidator;
import ru.petclinic.validation.ValidationResult;

import java.util.List;

/** Операции с владельцами: ввод и удаление с проверкой целостности. */
@Service
@Transactional
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository owners;
    private final PatientRepository patients;
    private final OwnerValidator validator;

    public Owner create(Owner owner) {
        ValidationResult result = validator.validate(owner);
        if (!result.isValid()) {
            throw new ValidationException(result);
        }
        owner.setId(null);
        return owners.save(owner);
    }

    /** Изменение ФИО, телефона и email. */
    public Owner update(long id, Owner input) {
        ValidationResult result = validator.validate(input);
        if (!result.isValid()) {
            throw new ValidationException(result);
        }
        Owner stored = owners.findById(id).orElseThrow(() -> new NotFoundException("Владелец", id));
        stored.setFullName(input.getFullName()).setPhone(input.getPhone()).setEmail(input.getEmail());
        return owners.save(stored);
    }

    @Transactional(readOnly = true)
    public Owner get(long id) {
        return owners.findById(id).orElseThrow(() -> new NotFoundException("Владелец", id));
    }

    @Transactional(readOnly = true)
    public List<Owner> list() {
        return owners.findAllByOrderByFullNameAsc();
    }

    /**
     * Нельзя удалить владельца, пока на него ссылается хоть один пациент. Спецификация запрещает только
     * активных, но мягко удалённые пациенты тоже хранятся в БД с внешним ключом на владельца.
     */
    public void delete(long id) {
        owners.findById(id).orElseThrow(() -> new NotFoundException("Владелец", id));
        long count = patients.countByOwnerId(id);
        if (count > 0) {
            throw new BusinessRuleException("Нельзя удалить владельца: пациентов в базе - " + count);
        }
        owners.deleteById(id);
    }
}
