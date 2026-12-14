package ru.petclinic.list;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.web.util.UriComponentsBuilder;
import ru.petclinic.model.AppointmentStatus;
import ru.petclinic.model.Species;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Параметры списка пациентов. По умолчанию: удалённые скрыты, сортировка по дате регистрации по убыванию,
 * 20 записей на странице. Фильтры по приёмам (даты, статус) действуют вместе: нужен приём, подходящий под все.
 */
@Getter
@Setter
@Accessors(chain = true)
public class PatientQuery extends ListQuery {

    public enum SortBy { NAME, LAST_VISIT, OWNER, CREATED }

    private String search;
    private List<Species> species = new ArrayList<>();
    private LocalDate visitFrom;
    private LocalDate visitTo;
    private AppointmentStatus status;
    private boolean showDeleted;

    @Setter(AccessLevel.NONE)
    private SortBy sortBy = SortBy.CREATED;

    @Setter(AccessLevel.NONE)
    private boolean descending = true;

    /** Собирает запрос из параметров страницы; неизвестная сортировка заменяется на «по дате регистрации». */
    public static PatientQuery of(String search, List<Species> species, LocalDate from, LocalDate to,
                                  AppointmentStatus status, boolean showDeleted, String sort, String dir,
                                  int size, int page) {
        PatientQuery query = new PatientQuery().setSearch(search).setSpecies(species).setVisitFrom(from)
                .setVisitTo(to).setStatus(status).setShowDeleted(showDeleted)
                .sort(parseSort(sort), !"asc".equals(dir));
        query.applySize(size);
        query.applyPage(page);
        return query;
    }

    public PatientQuery setSpecies(List<Species> species) {
        this.species = species == null ? new ArrayList<>() : species;
        return this;
    }

    /** Сортировка по одной колонке за раз. */
    public PatientQuery sort(SortBy sortBy, boolean descending) {
        this.sortBy = sortBy;
        this.descending = descending;
        return this;
    }

    public boolean hasVisitFilter() {
        return visitFrom != null || visitTo != null || status != null;
    }

    /** Имя сортировки для параметра sort в адресе: name, visit, owner, created. */
    public String getSortParam() {
        return switch (sortBy) {
            case NAME -> "name";
            case LAST_VISIT -> "visit";
            case OWNER -> "owner";
            case CREATED -> "created";
        };
    }

    /** Параметры без номера страницы, готовые для ссылок на страницы и экспорт. */
    public String toQueryString() {
        UriComponentsBuilder b = UriComponentsBuilder.newInstance();
        if (search != null && !search.isBlank()) {
            b.queryParam("q", search.strip());
        }
        species.forEach(s -> b.queryParam("species", s.name()));
        if (visitFrom != null) {
            b.queryParam("from", visitFrom.toString());
        }
        if (visitTo != null) {
            b.queryParam("to", visitTo.toString());
        }
        if (status != null) {
            b.queryParam("status", status.name());
        }
        if (showDeleted) {
            b.queryParam("deleted", "true");
        }
        b.queryParam("sort", getSortParam());
        b.queryParam("dir", descending ? "desc" : "asc");
        b.queryParam("size", getSize());
        return b.build().encode().getQuery();
    }

    private static SortBy parseSort(String value) {
        if (value == null) {
            return SortBy.CREATED;
        }
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "name" -> SortBy.NAME;
            case "visit" -> SortBy.LAST_VISIT;
            case "owner" -> SortBy.OWNER;
            default -> SortBy.CREATED;
        };
    }
}
