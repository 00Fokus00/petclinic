package ru.petclinic.repository;

import org.springframework.data.repository.Repository;
import ru.petclinic.model.AppUser;
import ru.petclinic.model.Role;

import java.util.List;
import java.util.Optional;

/** Пользователи системы. */
public interface UserRepository extends Repository<AppUser, String> {

    Optional<AppUser> findById(String login);

    /** Например, все ветеринарные врачи для выпадающего списка приёма. */
    List<AppUser> findAllByRoleOrderByLogin(Role role);
}
