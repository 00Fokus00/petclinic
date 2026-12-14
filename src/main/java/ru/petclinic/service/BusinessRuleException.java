package ru.petclinic.service;

/** Операция нарушает бизнес-правило (например, удаление владельца с пациентами). */
public class BusinessRuleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
