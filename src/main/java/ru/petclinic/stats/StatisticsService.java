package ru.petclinic.stats;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.petclinic.list.AppointmentListingService;
import ru.petclinic.list.AppointmentQuery;

import java.time.LocalDate;

/** Статистика приёмов за выбранный период (границы включительно). */
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final AppointmentListingService listing;

    public Statistics forPeriod(LocalDate from, LocalDate to) {
        return Statistics.of(listing.all(AppointmentQuery.of(from, to, null, null, 20, 1)));
    }
}
