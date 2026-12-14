package ru.petclinic.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.ModelAndView;
import ru.petclinic.model.Role;
import ru.petclinic.service.AccessDeniedException;
import ru.petclinic.service.BusinessRuleException;
import ru.petclinic.service.NotFoundException;

import java.util.HashMap;
import java.util.Map;

/** Общее для всех страниц: роль и логин для шапки, страница ошибки с нужным HTTP-статусом. */
@ControllerAdvice
public class WebAdvice {

    @ModelAttribute("isAdmin")
    boolean isAdmin(WebRequest request) {
        return CurrentUser.roleOf(request) == Role.ADMIN;
    }

    @ModelAttribute("currentLogin")
    String currentLogin(WebRequest request) {
        return CurrentUser.loginOf(request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    ModelAndView accessDenied(AccessDeniedException e, WebRequest request) {
        return error("Нет прав", e.getMessage(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(NotFoundException.class)
    ModelAndView notFound(NotFoundException e, WebRequest request) {
        return error("Не найдено", e.getMessage(), HttpStatus.NOT_FOUND, request);
    }

    @ExceptionHandler(BusinessRuleException.class)
    ModelAndView businessRule(BusinessRuleException e, WebRequest request) {
        return error("Операция невозможна", e.getMessage(), HttpStatus.CONFLICT, request);
    }

    /** @ModelAttribute-методы в обработчиках исключений не вызываются, поэтому значения для шапки кладём сами. */
    private ModelAndView error(String title, String message, HttpStatus status, WebRequest request) {
        Map<String, Object> model = new HashMap<>();
        model.put("title", title);
        model.put("message", message);
        model.put("isAdmin", isAdmin(request));
        model.put("currentLogin", currentLogin(request));
        return new ModelAndView("error", model, status);
    }
}
