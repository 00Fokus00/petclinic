package ru.petclinic.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Приём: событие оказания ветеринарной помощи с датой, жалобами, диагнозом и стоимостью. */
@Getter
@Setter
@Accessors(chain = true)
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id")
    private Long patientId;

    /** Логин пользователя с ролью ветеринарный врач. */
    @Column(name = "vet_login")
    private String vetLogin;

    @Column(name = "visit_at")
    private LocalDateTime visitAt;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    /** Причина обращения / жалобы, до 1000 символов. */
    private String complaints;

    /** Диагноз, до 500 символов. */
    private String diagnosis;

    /** Стоимость, 2 знака после запятой, от 0.00 до 999 999.99. */
    private BigDecimal cost;

    /** Пациент только для чтения (для таблиц); записывается через patientId. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "patient_id", insertable = false, updatable = false)
    private Patient patient;
}
