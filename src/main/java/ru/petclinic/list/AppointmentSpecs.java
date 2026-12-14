package ru.petclinic.list;

import jakarta.persistence.criteria.Predicate;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;
import ru.petclinic.model.Appointment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Условия WHERE для списка приёмов. */
@UtilityClass
public class AppointmentSpecs {

    public Specification<Appointment> from(AppointmentQuery q) {
        return (root, query, cb) -> {
            List<Predicate> where = new ArrayList<>();
            if (q.getFrom() != null) {
                where.add(cb.greaterThanOrEqualTo(root.<LocalDateTime>get("visitAt"), q.getFrom().atStartOfDay()));
            }
            if (q.getTo() != null) {
                where.add(cb.lessThan(root.<LocalDateTime>get("visitAt"), q.getTo().plusDays(1).atStartOfDay()));
            }
            if (q.getStatus() != null) {
                where.add(cb.equal(root.get("status"), q.getStatus()));
            }
            if (q.getPatientId() != null) {
                where.add(cb.equal(root.get("patientId"), q.getPatientId()));
            }
            return cb.and(where.toArray(new Predicate[0]));
        };
    }
}
