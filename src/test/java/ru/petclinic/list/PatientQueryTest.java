package ru.petclinic.list;

import org.junit.jupiter.api.Test;
import ru.petclinic.model.Species;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientQueryTest {

    private static PatientQuery query(String sort, String dir, int size, int page) {
        return PatientQuery.of("", null, null, null, null, false, sort, dir, size, page);
    }

    @Test
    void pageSize_50IsAccepted() {
        assertEquals(50, query("created", "desc", 50, 1).getSize());
    }

    @Test
    void pageSize_notFrom20_50_100_becomes20() {
        assertEquals(20, query("created", "desc", 33, 1).getSize());
    }

    @Test
    void pageNumberBelowOne_becomesFirstPage() {
        assertEquals(1, query("created", "desc", 20, 0).getPage());
    }

    @Test
    void unknownSort_fallsBackToRegistrationDateDescending() {
        PatientQuery query = PatientQuery.of("", null, null, null, null, false, "unknown", null, 20, 1);

        assertEquals(PatientQuery.SortBy.CREATED, query.getSortBy());
        assertTrue(query.isDescending());
    }
}
