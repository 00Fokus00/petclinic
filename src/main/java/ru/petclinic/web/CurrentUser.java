package ru.petclinic.web;

import lombok.experimental.UtilityClass;
import org.springframework.web.context.request.WebRequest;
import ru.petclinic.model.Role;

import java.security.Principal;

/** Кто выполняет запрос: логин и роль из сессии Spring Security. */
@UtilityClass
class CurrentUser {

    Role roleOf(WebRequest request) {
        return request.isUserInRole("ADMIN") ? Role.ADMIN : Role.VET;
    }

    String loginOf(WebRequest request) {
        Principal principal = request.getUserPrincipal();
        return principal == null ? null : principal.getName();
    }
}
