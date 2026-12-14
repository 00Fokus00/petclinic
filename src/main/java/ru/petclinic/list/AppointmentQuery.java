package ru.petclinic.list;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.web.util.UriComponentsBuilder;
import ru.petclinic.model.AppointmentStatus;

import java.time.LocalDate;

/** Параметры списка приёмов: диапазон дат, статус, пациент. Порядок: новые приёмы сверху. */
@Getter
@Setter
@Accessors(chain = true)
public class AppointmentQuery extends ListQuery {

    private LocalDate from;
    private LocalDate to;
    private AppointmentStatus status;
    private Long patientId;

    public static AppointmentQuery of(LocalDate from, LocalDate to, AppointmentStatus status, Long patientId,
                                      int size, int page) {
        AppointmentQuery query = new AppointmentQuery().setFrom(from).setTo(to).setStatus(status)
                .setPatientId(patientId);
        query.applySize(size);
        query.applyPage(page);
        return query;
    }

    /** Параметры без номера страницы, готовые для ссылок на страницы и экспорт. */
    public String toQueryString() {
        UriComponentsBuilder b = UriComponentsBuilder.newInstance();
        if (from != null) {
            b.queryParam("from", from.toString());
        }
        if (to != null) {
            b.queryParam("to", to.toString());
        }
        if (status != null) {
            b.queryParam("status", status.name());
        }
        if (patientId != null) {
            b.queryParam("patientId", patientId);
        }
        b.queryParam("size", getSize());
        return b.build().encode().getQuery();
    }
}
