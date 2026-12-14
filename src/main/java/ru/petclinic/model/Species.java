package ru.petclinic.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Справочник видов животных. */
@Getter
@RequiredArgsConstructor
public enum Species {
    DOG("собака"),
    CAT("кошка"),
    RODENT("грызун"),
    BIRD("птица"),
    REPTILE("рептилия"),
    OTHER("другое");

    private final String title;
}
