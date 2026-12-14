package ru.petclinic.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import ru.petclinic.model.AppUser;
import ru.petclinic.repository.UserRepository;

/** Берёт логин, хеш пароля и роль из таблицы users. */
@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository users;

    @Override
    public UserDetails loadUserByUsername(String login) {
        AppUser user = users.findById(login)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + login));
        return User.withUsername(user.getLogin())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .build();
    }
}
