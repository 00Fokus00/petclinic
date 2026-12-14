package ru.petclinic.repository;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.Repository;
import ru.petclinic.model.Patient;

/** Поиск пациентов с динамическими фильтрами (Specification), сортировкой и страницами: всё выполняет БД. */
public interface PatientSearchRepository extends Repository<Patient, Long>, JpaSpecificationExecutor<Patient> {
}
