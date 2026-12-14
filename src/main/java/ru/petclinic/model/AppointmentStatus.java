package ru.petclinic.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Статус приёма. */
@Getter
@RequiredArgsConstructor
public enum AppointmentStatus {
    PLANNED("Запланирован"),
    DONE("Завершен"),
    CANCELLED("Отменен");

    private final String title;
}
