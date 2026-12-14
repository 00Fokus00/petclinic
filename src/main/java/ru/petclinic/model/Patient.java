package ru.petclinic.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.Formula;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Пациент: животное, зарегистрированное в клинике. */
@Getter
@Setter
@Accessors(chain = true)
@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Species species;

    private String breed;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    private Sex sex;

    /** Кастрирован / стерилизована. */
    private boolean neutered;

    @Column(name = "owner_id")
    private Long ownerId;

    /** Признак мягкого удаления (is_deleted). */
    @Column(name = "is_deleted")
    private boolean deleted;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /** Владелец только для чтения (поиск и сортировка по ФИО); записывается через ownerId. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", insertable = false, updatable = false)
    private Owner owner;

    /**
     * Дата последнего завершённого приёма, вычисляется из таблицы приёмов. Если приёмов не было, база отдаёт
     * 1970-01-01: так сортировка обходится без NULL (нет приёмов = «самый давний»).
     */
    @Formula("(select coalesce(max(a.visit_at), '1970-01-01') from appointments a "
            + "where a.patient_id = id and a.status = 'DONE')")
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private LocalDateTime lastVisit;

    /** Дата последнего приёма или null, если завершённых приёмов нет. */
    public LocalDateTime getLastVisitAt() {
        return lastVisit == null || lastVisit.toLocalDate().equals(LocalDate.EPOCH) ? null : lastVisit;
    }
}
