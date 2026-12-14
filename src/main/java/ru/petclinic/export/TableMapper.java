package ru.petclinic.export;

import lombok.experimental.UtilityClass;
import ru.petclinic.model.Appointment;
import ru.petclinic.model.Patient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Превращает пациентов и приёмы в строки таблицы выгрузки (те же колонки, что на экране). */
@UtilityClass
public class TableMapper {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public Table patients(List<Patient> patients) {
        List<List<String>> rows = patients.stream().map(p -> List.of(
                p.getName(),
                p.getSpecies().getTitle(),
                text(p.getBreed()),
                date(p.getBirthDate()),
                p.getSex() == null ? "" : p.getSex().getTitle(),
                p.isNeutered() ? "да" : "нет",
                p.getOwner().getFullName(),
                p.getOwner().getPhone(),
                dateTime(p.getLastVisitAt()),
                dateTime(p.getCreatedAt()),
                p.isDeleted() ? "удалён" : "")).toList();
        return new Table("Пациенты",
                List.of("Кличка", "Вид", "Порода", "Дата рождения", "Пол", "Кастрирован", "Владелец", "Телефон",
                        "Последний приём", "Зарегистрирован", "Статус"),
                rows);
    }

    public Table appointments(List<Appointment> appointments) {
        List<List<String>> rows = appointments.stream().map(a -> List.of(
                dateTime(a.getVisitAt()),
                a.getPatient().getName(),
                a.getPatient().getOwner().getFullName(),
                a.getVetLogin(),
                a.getStatus().getTitle(),
                text(a.getComplaints()),
                text(a.getDiagnosis()),
                cost(a.getCost()))).toList();
        return new Table("Приёмы",
                List.of("Дата и время", "Пациент", "Владелец", "Врач", "Статус", "Жалобы", "Диагноз",
                        "Стоимость, руб."),
                rows);
    }

    private String text(String value) {
        return value == null ? "" : value;
    }

    private String date(LocalDate value) {
        return value == null ? "" : value.format(DATE);
    }

    private String dateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME);
    }

    private String cost(BigDecimal value) {
        return value == null ? "" : value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}
