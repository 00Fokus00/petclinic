package ru.petclinic.export;

import java.util.List;

/** Таблица для выгрузки: заголовок документа, заголовки колонок и строки. */
public record Table(String title, List<String> headers, List<List<String>> rows) {
}
