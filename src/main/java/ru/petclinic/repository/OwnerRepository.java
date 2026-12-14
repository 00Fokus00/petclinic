package ru.petclinic.repository;

import org.springframework.data.repository.Repository;
import ru.petclinic.model.Owner;

import java.util.List;
import java.util.Optional;

/** Хранилище владельцев (реализацию создаёт Spring Data). */
public interface OwnerRepository extends Repository<Owner, Long> {

    Owner save(Owner owner);

    Optional<Owner> findById(Long id);

    List<Owner> findAll();

    /** Для выпадающих списков и таблицы владельцев: запрос строится по имени метода. */
    List<Owner> findAllByOrderByFullNameAsc();

    void deleteById(Long id);
}
