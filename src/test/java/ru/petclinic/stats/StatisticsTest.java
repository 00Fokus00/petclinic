package ru.petclinic.stats;

import org.junit.jupiter.api.Test;
import ru.petclinic.TestData;
import ru.petclinic.model.Appointment;
import ru.petclinic.model.AppointmentStatus;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatisticsTest {

    private static Appointment appointment(AppointmentStatus status, String cost) {
        return TestData.validAppointment().setStatus(status).setCost(cost == null ? null : new BigDecimal(cost));
    }

    @Test
    void revenue_sumsOnlyDoneAppointments() {
        List<Appointment> list = List.of(
                appointment(AppointmentStatus.DONE, "1500.50"),
                appointment(AppointmentStatus.DONE, "500.00"),
                appointment(AppointmentStatus.PLANNED, "9999.00"),
                appointment(AppointmentStatus.CANCELLED, "700.00"));

        Statistics stats = Statistics.of(list);

        assertEquals(new BigDecimal("2000.50"), stats.revenue());
    }

    @Test
    void counts_areSplitByStatus() {
        List<Appointment> list = List.of(
                appointment(AppointmentStatus.DONE, null),
                appointment(AppointmentStatus.PLANNED, null),
                appointment(AppointmentStatus.PLANNED, null),
                appointment(AppointmentStatus.CANCELLED, null));

        Statistics stats = Statistics.of(list);

        assertEquals(List.of(4, 2, 1, 1), List.of(stats.total(), stats.planned(), stats.done(), stats.cancelled()));
    }

    @Test
    void emptyPeriod_givesZeros() {
        Statistics stats = Statistics.of(List.of());

        assertEquals(BigDecimal.ZERO, stats.revenue());
    }
}
