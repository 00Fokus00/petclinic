package ru.petclinic.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.petclinic.model.AppUser;
import ru.petclinic.model.Appointment;
import ru.petclinic.model.Role;
import ru.petclinic.repository.AppointmentRepository;
import ru.petclinic.repository.PatientRepository;
import ru.petclinic.repository.UserRepository;
import ru.petclinic.validation.AppointmentValidator;
import ru.petclinic.validation.ValidationResult;

import java.util.List;

/**
 * Операции с приёмами. Администратор записывает на приём и меняет любые поля; врач меняет только медицинские
 * данные (жалобы, диагноз, статус, стоимость) и только в своих приёмах.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointments;
    private final PatientRepository patients;
    private final UserRepository users;
    private final AppointmentValidator validator;

    public Appointment create(Appointment appointment) {
        check(appointment);
        appointment.setId(null);
        return appointments.save(appointment);
    }

    public Appointment update(long id, Appointment input, String login, Role role) {
        Appointment stored = find(id);
        if (role != Role.ADMIN && !stored.getVetLogin().equals(login)) {
            throw new AccessDeniedException("Врач может изменять только свои приемы");
        }
        Appointment candidate = copyOf(stored);
        applyMedical(candidate, input);
        if (role == Role.ADMIN) {
            candidate.setPatientId(input.getPatientId()).setVetLogin(input.getVetLogin())
                    .setVisitAt(input.getVisitAt());
        }
        check(candidate);
        applyMedical(stored, candidate);
        stored.setPatientId(candidate.getPatientId()).setVetLogin(candidate.getVetLogin())
                .setVisitAt(candidate.getVisitAt());
        return appointments.save(stored);
    }

    public void delete(long id) {
        find(id);
        appointments.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Appointment get(long id) {
        return find(id);
    }

    /** Ветеринарные врачи для выбора в форме. */
    @Transactional(readOnly = true)
    public List<AppUser> vets() {
        return users.findAllByRoleOrderByLogin(Role.VET);
    }

    private Appointment find(long id) {
        return appointments.findById(id).orElseThrow(() -> new NotFoundException("Прием", id));
    }

    private void check(Appointment appointment) {
        ValidationResult result = validator.validate(appointment);
        if (!result.isValid()) {
            throw new ValidationException(result);
        }
        patients.findById(appointment.getPatientId())
                .orElseThrow(() -> new NotFoundException("Пациент", appointment.getPatientId()));
        boolean vetExists = users.findById(appointment.getVetLogin())
                .filter(u -> u.getRole() == Role.VET).isPresent();
        if (!vetExists) {
            throw new BusinessRuleException("Ветеринарный врач с логином «" + appointment.getVetLogin()
                    + "» не найден");
        }
    }

    private static void applyMedical(Appointment target, Appointment source) {
        target.setComplaints(source.getComplaints()).setDiagnosis(source.getDiagnosis())
                .setStatus(source.getStatus()).setCost(source.getCost());
    }

    private static Appointment copyOf(Appointment source) {
        Appointment copy = new Appointment().setId(source.getId()).setPatientId(source.getPatientId())
                .setVetLogin(source.getVetLogin()).setVisitAt(source.getVisitAt());
        applyMedical(copy, source);
        return copy;
    }
}
