package ru.petclinic.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Пол животного. */
@Getter
@RequiredArgsConstructor
public enum Sex {
    MALE("самец"),
    FEMALE("самка");

    private final String title;
}
