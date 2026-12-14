package ru.petclinic.list;

import lombok.Getter;

import java.util.List;

/** Общее для списков: номер страницы и размер страницы (20, 50 или 100; по умолчанию 20). */
@Getter
public abstract class ListQuery {

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final List<Integer> PAGE_SIZES = List.of(20, 50, 100);

    private int page = 1;

    private int size = DEFAULT_PAGE_SIZE;

    /** Номер страницы не меньше 1. */
    protected void applyPage(int page) {
        this.page = Math.max(1, page);
    }

    /** Допустимы только 20, 50 и 100, всё остальное заменяется на 20. */
    protected void applySize(int size) {
        this.size = PAGE_SIZES.contains(size) ? size : DEFAULT_PAGE_SIZE;
    }
}
