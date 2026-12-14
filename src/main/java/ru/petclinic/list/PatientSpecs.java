package ru.petclinic.list;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;
import ru.petclinic.model.Appointment;
import ru.petclinic.model.Owner;
import ru.petclinic.model.Patient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Условия WHERE для списка пациентов. Все фильтры работают одновременно (логическое И). */
@UtilityClass
public class PatientSpecs {

    public Specification<Patient> from(PatientQuery q) {
        return (root, query, cb) -> {
            List<Predicate> where = new ArrayList<>();

            if (!q.isShowDeleted()) {
                where.add(cb.isFalse(root.get("deleted")));
            }
            if (!q.getSpecies().isEmpty()) {
                where.add(root.get("species").in(q.getSpecies()));
            }
            String text = q.getSearch() == null ? "" : q.getSearch().strip().toLowerCase(Locale.ROOT);
            if (!text.isEmpty()) {
                Join<Patient, Owner> owner = root.join("owner");
                String pattern = "%" + escapeLike(text) + "%";
                where.add(cb.or(
                        cb.like(cb.lower(root.<String>get("name")), pattern, '\\'),
                        cb.like(cb.lower(owner.<String>get("fullName")), pattern, '\\'),
                        cb.like(cb.lower(owner.<String>get("phone")), pattern, '\\')));
            }
            if (q.hasVisitFilter()) {
                Subquery<Long> visits = query.subquery(Long.class);
                Root<Appointment> a = visits.from(Appointment.class);
                List<Predicate> conditions = new ArrayList<>();
                conditions.add(cb.equal(a.get("patientId"), root.get("id")));
                if (q.getVisitFrom() != null) {
                    conditions.add(cb.greaterThanOrEqualTo(a.<LocalDateTime>get("visitAt"),
                            q.getVisitFrom().atStartOfDay()));
                }
                if (q.getVisitTo() != null) {
                    conditions.add(cb.lessThan(a.<LocalDateTime>get("visitAt"),
                            q.getVisitTo().plusDays(1).atStartOfDay()));
                }
                if (q.getStatus() != null) {
                    conditions.add(cb.equal(a.get("status"), q.getStatus()));
                }
                visits.select(a.<Long>get("id")).where(conditions.toArray(new Predicate[0]));
                where.add(cb.exists(visits));
            }
            return cb.and(where.toArray(new Predicate[0]));
        };
    }

    /** Символы % и _ в тексте поиска ищутся как обычные символы. */
    String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
