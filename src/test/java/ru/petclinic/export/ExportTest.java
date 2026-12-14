package ru.petclinic.export;

import org.junit.jupiter.api.Test;
import ru.petclinic.TestData;
import ru.petclinic.model.Patient;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportTest {

    private static final Table SAMPLE = new Table("Тест", List.of("Кличка", "Заметка"),
            List.of(List.of("Барсик", "говорит \"мяу\"; громко")));

    @Test
    void csv_startsWithBomAndHeader_andQuotesSpecialCharacters() {
        String csv = new String(CsvExporter.write(SAMPLE), StandardCharsets.UTF_8);

        assertEquals("\uFEFFКличка;Заметка\r\nБарсик;\"говорит \"\"мяу\"\"; громко\"\r\n", csv);
    }

    @Test
    void patientsTable_hasRowPerPatientWithOwnerAndSpecies() {
        Patient patient = TestData.validPatient().setOwner(TestData.validOwner());

        Table table = TableMapper.patients(List.of(patient));

        assertEquals(List.of("Барсик", "кошка"), table.rows().get(0).subList(0, 2));
    }
}
