package ru.petclinic.web;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.petclinic.stats.StatisticsService;

import java.time.Clock;
import java.time.LocalDate;

/** Статистика для администратора: приёмы и выручка за период. По умолчанию - последние 30 дней. */
@Controller
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statistics;
    private final Clock clock;

    @GetMapping("/stats")
    public String page(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {
        LocalDate end = to != null ? to : LocalDate.now(clock);
        LocalDate start = from != null ? from : end.minusDays(29);
        model.addAttribute("from", start);
        model.addAttribute("to", end);
        model.addAttribute("stats", statistics.forPeriod(start, end));
        return "stats";
    }
}
