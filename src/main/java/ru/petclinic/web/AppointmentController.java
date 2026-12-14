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
import ru.petclinic.list.AppointmentListingService;
import ru.petclinic.list.AppointmentQuery;
import ru.petclinic.list.ListQuery;
import ru.petclinic.model.Appointment;
import ru.petclinic.model.AppointmentStatus;
import ru.petclinic.service.AppointmentService;
import ru.petclinic.service.PatientService;
import ru.petclinic.service.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Страницы приёмов: список с фильтрами и экспортом, запись, изменение, удаление. Права по ролям задаёт
 * SecurityConfig, а «врач меняет только свои приёмы и только медицинские поля» проверяет AppointmentService.
 */
@Controller
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AppointmentListingService listing;
    private final PatientService patientService;

    @GetMapping("/appointments")
    public String list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(required = false) AppointmentStatus status,
                       @RequestParam(required = false) Long patientId,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        AppointmentQuery query = AppointmentQuery.of(from, to, status, patientId, size, page);
        Page<Appointment> result = listing.page(query);

        model.addAttribute("result", result);
        model.addAttribute("query", query);
        model.addAttribute("queryString", query.toQueryString());
        model.addAttribute("allStatuses", AppointmentStatus.values());
        model.addAttribute("pageSizes", ListQuery.PAGE_SIZES);
        return "appointments";
    }

    @GetMapping("/appointments/export.csv")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) Long patientId) {
        AppointmentQuery query = AppointmentQuery.of(from, to, status, patientId, 20, 1);
        byte[] body = CsvExporter.write(TableMapper.appointments(listing.all(query)));
        return Downloads.file(body, "appointments.csv", "text/csv; charset=UTF-8");
    }

    @GetMapping("/appointments/new")
    public String newForm(@RequestParam(required = false) Long patientId, Model model) {
        Appointment draft = new Appointment().setPatientId(patientId).setStatus(AppointmentStatus.PLANNED);
        model.addAllAttributes(formModel(draft, Map.of()));
        return "appointment-form";
    }

    @GetMapping("/appointments/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        model.addAllAttributes(formModel(appointmentService.get(id), Map.of()));
        return "appointment-form";
    }

    @PostMapping("/appointments")
    public ModelAndView create(@RequestParam(required = false) Long patientId,
                               @RequestParam(required = false) String vetLogin,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                               LocalDateTime visitAt,
                               @RequestParam(required = false) AppointmentStatus status,
                               @RequestParam(required = false) String complaints,
                               @RequestParam(required = false) String diagnosis,
                               @RequestParam(required = false) BigDecimal cost) {
        Appointment appointment = draft(patientId, vetLogin, visitAt, status, complaints, diagnosis, cost);
        try {
            appointmentService.create(appointment);
            return new ModelAndView("redirect:/appointments");
        } catch (ValidationException e) {
            return new ModelAndView("appointment-form", formModel(appointment, e.getResult().getErrors()),
                    HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/appointments/{id}")
    public ModelAndView update(@PathVariable long id,
                               @RequestParam(required = false) Long patientId,
                               @RequestParam(required = false) String vetLogin,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                               LocalDateTime visitAt,
                               @RequestParam(required = false) AppointmentStatus status,
                               @RequestParam(required = false) String complaints,
                               @RequestParam(required = false) String diagnosis,
                               @RequestParam(required = false) BigDecimal cost,
                               WebRequest request) {
        Appointment appointment = draft(patientId, vetLogin, visitAt, status, complaints, diagnosis, cost).setId(id);
        try {
            appointmentService.update(id, appointment, CurrentUser.loginOf(request), CurrentUser.roleOf(request));
            return new ModelAndView("redirect:/appointments");
        } catch (ValidationException e) {
            return new ModelAndView("appointment-form", formModel(appointment, e.getResult().getErrors()),
                    HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/appointments/{id}/delete")
    public String delete(@PathVariable long id) {
        appointmentService.delete(id);
        return "redirect:/appointments";
    }

    private static Appointment draft(Long patientId, String vetLogin, LocalDateTime visitAt,
                                     AppointmentStatus status, String complaints, String diagnosis,
                                     BigDecimal cost) {
        return new Appointment().setPatientId(patientId)
                .setVetLogin(vetLogin == null || vetLogin.isBlank() ? null : vetLogin)
                .setVisitAt(visitAt).setStatus(status)
                .setComplaints(blankToNull(complaints)).setDiagnosis(blankToNull(diagnosis)).setCost(cost);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Map<String, Object> formModel(Appointment appointment, Map<String, String> errors) {
        Map<String, Object> model = new HashMap<>();
        model.put("appointment", appointment);
        model.put("errors", errors);
        model.put("patients", patientService.listActive());
        model.put("vets", appointmentService.vets());
        model.put("allStatuses", AppointmentStatus.values());
        return model;
    }
}
