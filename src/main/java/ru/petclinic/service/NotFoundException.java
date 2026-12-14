package ru.petclinic.service;

/** Запись с указанным ID не найдена. */
public class NotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String entity, long id) {
        super(entity + " с ID " + id + " не найден");
    }
}
