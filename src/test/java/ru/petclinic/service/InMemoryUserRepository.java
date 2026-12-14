package ru.petclinic.service;

import ru.petclinic.model.AppUser;
import ru.petclinic.model.Role;
import ru.petclinic.repository.UserRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Fake: пользователи в памяти. */
class InMemoryUserRepository implements UserRepository {

    private final Map<String, AppUser> storage = new LinkedHashMap<>();

    InMemoryUserRepository add(String login, Role role) {
        storage.put(login, new AppUser().setLogin(login).setPasswordHash("{noop}x").setRole(role));
        return this;
    }

    @Override
    public Optional<AppUser> findById(String login) {
        return Optional.ofNullable(storage.get(login));
    }

    @Override
    public List<AppUser> findAllByRoleOrderByLogin(Role role) {
        return storage.values().stream().filter(u -> u.getRole() == role)
                .sorted(Comparator.comparing(AppUser::getLogin)).toList();
    }
}
