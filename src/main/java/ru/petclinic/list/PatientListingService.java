package ru.petclinic.list;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.petclinic.model.Patient;
import ru.petclinic.repository.PatientSearchRepository;

import java.util.List;

/** Список пациентов для таблицы (одна страница) и для экспорта (все подходящие записи в том же порядке). */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PatientListingService {

    private final PatientSearchRepository repository;

    public Page<Patient> page(PatientQuery query) {
        return repository.findAll(PatientSpecs.from(query),
                PageRequest.of(query.getPage() - 1, query.getSize(), sort(query)));
    }

    public List<Patient> all(PatientQuery query) {
        return repository.findAll(PatientSpecs.from(query), sort(query));
    }

    /** Одна колонка выбранного порядка плюс id, чтобы страницы не «плавали» при равных значениях. */
    static Sort sort(PatientQuery query) {
        Sort.Direction direction = query.isDescending() ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort.Order primary = switch (query.getSortBy()) {
            case NAME -> new Sort.Order(direction, "name").ignoreCase();
            case OWNER -> new Sort.Order(direction, "owner.fullName").ignoreCase();
            case LAST_VISIT -> new Sort.Order(direction, "lastVisit");
            case CREATED -> new Sort.Order(direction, "createdAt");
        };
        return Sort.by(primary, Sort.Order.asc("id"));
    }
}
