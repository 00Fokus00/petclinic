package ru.petclinic.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** Пользователь системы: администратор или ветеринарный врач. */
@Getter
@Setter
@Accessors(chain = true)
@Entity
@Table(name = "users")
public class AppUser {

    @Id
    private String login;

    /** Хеш пароля с префиксом алгоритма, например {bcrypt}$2a$... */
    @Column(name = "password_hash")
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private Role role;
}
