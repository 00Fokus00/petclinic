package ru.petclinic.web;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.ModelAndView;
import ru.petclinic.export.CsvExporter;
import ru.petclinic.export.TableMapper;
import ru.petclinic.list.ListQuery;
import ru.petclinic.list.PatientListingService;
import ru.petclinic.list.PatientQuery;
import ru.petclinic.model.AppointmentStatus;
import ru.petclinic.model.Patient;
import ru.petclinic.model.Sex;
import ru.petclinic.model.Species;
import ru.petclinic.service.OwnerService;
import ru.petclinic.service.PatientService;
import ru.petclinic.service.ValidationException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Страницы пациентов: список с фильтрами и экспортом, добавление, изменение, удаление, восстановление. */
@Controller
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final PatientListingService listing;
    private final OwnerService ownerService;

    @GetMapping("/")
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(required = false) List<Species> species,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(required = false) AppointmentStatus status,
                       @RequestParam(defaultValue = "false") boolean deleted,
                       @RequestParam(defaultValue = "created") String sort,
                       @RequestParam(defaultValue = "desc") String dir,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        PatientQuery query = PatientQuery.of(q, species, from, to, status, deleted, sort, dir, size, page);
        Page<Patient> result = listing.page(query);

        model.addAttribute("result", result);
        model.addAttribute("query", query);
        model.addAttribute("queryString", query.toQueryString());
        model.addAttribute("allSpecies", Species.values());
        model.addAttribute("allStatuses", AppointmentStatus.values());
        model.addAttribute("pageSizes", ListQuery.PAGE_SIZES);
        return "patients";
    }

    @GetMapping("/patients/export.csv")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(defaultValue = "") String q,
                       @RequestParam(required = false) List<Species> species,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(required = false) AppointmentStatus status,
                       @RequestParam(defaultValue = "false") boolean deleted,
                       @RequestParam(defaultValue = "created") String sort,
                       @RequestParam(defaultValue = "desc") String dir) {
        PatientQuery query = PatientQuery.of(q, species, from, to, status, deleted, sort, dir, 20, 1);
        byte[] body = CsvExporter.write(TableMapper.patients(listing.all(query)));
        return Downloads.file(body, "patients.csv", "text/csv; charset=UTF-8");
    }

    @GetMapping("/patients/new")
    public String newForm(Model model) {
        model.addAllAttributes(formModel(new Patient(), Map.of()));
        return "patient-form";
    }

    @GetMapping("/patients/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        model.addAllAttributes(formModel(patientService.get(id), Map.of()));
        return "patient-form";
    }

    @PostMapping("/patients")
    public ModelAndView create(@RequestParam(required = false) String name,
                               @RequestParam(required = false) Species species,
                               @RequestParam(required = false) String breed,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                               LocalDate birthDate,
                               @RequestParam(required = false) Sex sex,
                               @RequestParam(defaultValue = "false") boolean neutered,
                               @RequestParam(required = false) Long ownerId) {
        Patient patient = draft(name, species, breed, birthDate, sex, neutered, ownerId);
        try {
            patientService.create(patient);
            return new ModelAndView("redirect:/");
        } catch (ValidationException e) {
            return new ModelAndView("patient-form", formModel(patient, e.getResult().getErrors()),
                    HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/patients/{id}")
    public ModelAndView update(@PathVariable long id,
                               @RequestParam(required = false) String name,
                               @RequestParam(required = false) Species species,
                               @RequestParam(required = false) String breed,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                               LocalDate birthDate,
                               @RequestParam(required = false) Sex sex,
                               @RequestParam(defaultValue = "false") boolean neutered,
                               @RequestParam(required = false) Long ownerId) {
        Patient patient = draft(name, species, breed, birthDate, sex, neutered, ownerId).setId(id);
        try {
            patientService.update(id, patient);
            return new ModelAndView("redirect:/");
        } catch (ValidationException e) {
            return new ModelAndView("patient-form", formModel(patient, e.getResult().getErrors()),
                    HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/patients/delete")
    public String delete(@RequestParam long id) {
        patientService.delete(id);
        return "redirect:/";
    }

    @PostMapping("/patients/restore")
    public String restore(@RequestParam long id, WebRequest request) {
        patientService.restore(id, CurrentUser.roleOf(request));
        return "redirect:/";
    }

    private static Patient draft(String name, Species species, String breed, LocalDate birthDate, Sex sex,
                                 boolean neutered, Long ownerId) {
        return new Patient().setName(name).setSpecies(species)
                .setBreed(breed == null || breed.isBlank() ? null : breed.trim())
                .setBirthDate(birthDate).setSex(sex).setNeutered(neutered).setOwnerId(ownerId);
    }

    private Map<String, Object> formModel(Patient patient, Map<String, String> errors) {
        Map<String, Object> model = new HashMap<>();
        model.put("patient", patient);
        model.put("errors", errors);
        model.put("owners", ownerService.list());
        model.put("allSpecies", Species.values());
        model.put("allSex", Sex.values());
        return model;
    }
}
