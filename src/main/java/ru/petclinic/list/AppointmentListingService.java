package ru.petclinic.list;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.petclinic.model.Appointment;
import ru.petclinic.repository.AppointmentSearchRepository;

import java.util.List;

/** Список приёмов для таблицы и для экспорта: сначала самые поздние. */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AppointmentListingService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("visitAt"), Sort.Order.desc("id"));

    private final AppointmentSearchRepository repository;

    public Page<Appointment> page(AppointmentQuery query) {
        return repository.findAll(AppointmentSpecs.from(query),
                PageRequest.of(query.getPage() - 1, query.getSize(), NEWEST_FIRST));
    }

    public List<Appointment> all(AppointmentQuery query) {
        return repository.findAll(AppointmentSpecs.from(query), NEWEST_FIRST);
    }
}
