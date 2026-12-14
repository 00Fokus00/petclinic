package ru.petclinic.stats;

import ru.petclinic.model.Appointment;
import ru.petclinic.model.AppointmentStatus;

import java.math.BigDecimal;
import java.util.List;

/**
 * Статистика за период: количество приёмов (всего и по статусам) и выручка. Выручка считается только по
 * завершённым приёмам: у запланированных и отменённых стоимость ещё не получена.
 */
public record Statistics(int total, int planned, int done, int cancelled, BigDecimal revenue) {

    public static Statistics of(List<Appointment> appointments) {
        return new Statistics(
                appointments.size(),
                count(appointments, AppointmentStatus.PLANNED),
                count(appointments, AppointmentStatus.DONE),
                count(appointments, AppointmentStatus.CANCELLED),
                appointments.stream()
                        .filter(a -> a.getStatus() == AppointmentStatus.DONE && a.getCost() != null)
                        .map(Appointment::getCost)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private static int count(List<Appointment> appointments, AppointmentStatus status) {
        return (int) appointments.stream().filter(a -> a.getStatus() == status).count();
    }
}
