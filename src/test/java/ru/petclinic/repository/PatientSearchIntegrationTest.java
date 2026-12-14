package ru.petclinic.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import ru.petclinic.TestData;
import ru.petclinic.list.PatientListingService;
import ru.petclinic.list.PatientQuery;
import ru.petclinic.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Поиск, фильтры, сортировка и страницы выполняются в БД
 * Тест создаёт свои записи с уникальной меткой в кличке и ищет только по ней,
 * поэтому демо-данные не мешают, а транзакция откатывается.
 */
@DataJpaTest(properties = "spring.sql.init.mode=always")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class PatientSearchIntegrationTest {

    private static final String MARK = "ТестМетка";

    @Autowired
    private OwnerRepository owners;
    @Autowired
    private PatientRepository patients;
    @Autowired
    private AppointmentRepository appointments;
    @Autowired
    private PatientSearchRepository searchRepository;
    @Autowired
    private UserRepository users;
    @Autowired
    private TestEntityManager em;

    private PatientListingService listing;
    private Owner owner;
    private String vet;

    @BeforeEach
    void setUp() {
        listing = new PatientListingService(searchRepository);
        owner = owners.save(TestData.validOwner().setFullName("Тестов Владелец").setPhone("+7 (999) 111-22-33"));
        vet = users.findAllByRoleOrderByLogin(Role.VET).get(0).getLogin();
    }

    private Patient patient(String suffix, Species species) {
        return patients.save(TestData.validPatient().setName(MARK + suffix).setSpecies(species)
                .setOwnerId(owner.getId()).setCreatedAt(LocalDateTime.now()));
    }

    private void visit(Patient patient, LocalDateTime when, AppointmentStatus status) {
        appointments.save(TestData.validAppointment().setPatientId(patient.getId()).setVetLogin(vet)
                .setVisitAt(when).setStatus(status));
    }

    private PatientQuery query() {
        return new PatientQuery().setSearch(MARK);
    }

    private List<String> names(PatientQuery query) {
        em.flush();
        em.clear();
        return listing.page(query).getContent().stream().map(Patient::getName).toList();
    }

    @Test
    void search_byOwnerPhone_findsPatient() {
        patient("А", Species.CAT);
        em.flush();

        List<String> found = names(new PatientQuery().setSearch("999) 111-22"));

        assertEquals(List.of(MARK + "А"), found);
    }

    @Test
    void speciesFilter_acceptsSeveralSpecies() {
        patient("Кот", Species.CAT);
        patient("Пёс", Species.DOG);
        patient("Птица", Species.BIRD);

        List<String> found = names(query().setSpecies(List.of(Species.CAT, Species.DOG)).sort(PatientQuery.SortBy.NAME, false));

        assertEquals(List.of(MARK + "Кот", MARK + "Пёс"), found);
    }

    @Test
    void deletedPatients_areHiddenUnlessRequested() {
        patient("Живой", Species.CAT);
        patients.save(patient("Удалённый", Species.CAT).setDeleted(true));

        assertEquals(List.of(MARK + "Живой"), names(query()));
    }

    @Test
    void visitFilter_matchesStatusAndDateRangeTogether() {
        Patient done = patient("Был", Species.CAT);
        Patient cancelled = patient("Отмена", Species.CAT);
        LocalDateTime when = LocalDateTime.of(2026, 3, 10, 12, 0);
        visit(done, when, AppointmentStatus.DONE);
        visit(cancelled, when, AppointmentStatus.CANCELLED);

        List<String> found = names(query().setStatus(AppointmentStatus.DONE)
                .setVisitFrom(LocalDate.of(2026, 3, 10)).setVisitTo(LocalDate.of(2026, 3, 10)));

        assertEquals(List.of(MARK + "Был"), found);
    }

    @Test
    void sortByLastVisit_descending_putsLatestVisitFirst() {
        Patient early = patient("Давно", Species.CAT);
        Patient late = patient("Недавно", Species.CAT);
        patient("Никогда", Species.CAT);
        visit(early, LocalDateTime.of(2025, 1, 1, 10, 0), AppointmentStatus.DONE);
        visit(late, LocalDateTime.of(2026, 1, 1, 10, 0), AppointmentStatus.DONE);

        List<String> found = names(query().sort(PatientQuery.SortBy.LAST_VISIT, true));

        assertEquals(List.of(MARK + "Недавно", MARK + "Давно", MARK + "Никогда"), found);
    }

    @Test
    void paging_firstPageHas20Records() {
        for (int i = 0; i < 25; i++) {
            patient(String.format("%02d", i), Species.CAT);
        }

        assertEquals(20, names(query().sort(PatientQuery.SortBy.NAME, false)).size());
    }

    @Test
    void paging_reportsTotalOfAllMatchingRecords() {
        for (int i = 0; i < 25; i++) {
            patient(String.format("%02d", i), Species.CAT);
        }
        em.flush();

        assertEquals(25, listing.page(query()).getTotalElements());
    }
}
