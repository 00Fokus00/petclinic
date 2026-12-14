package ru.petclinic.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import ru.petclinic.model.Owner;
import ru.petclinic.service.OwnerService;
import ru.petclinic.service.ValidationException;

import java.util.HashMap;
import java.util.Map;

/** Страница владельцев: список, добавление, изменение, удаление. Форма над списком служит и для изменения. */
@Controller
@RequiredArgsConstructor
public class OwnerController {

    private final OwnerService ownerService;

    @GetMapping("/owners")
    public String page(Model model) {
        model.addAllAttributes(pageModel(new Owner(), Map.of()));
        return "owners";
    }

    @GetMapping("/owners/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAllAttributes(pageModel(ownerService.get(id), Map.of()));
        return "owners";
    }

    @PostMapping("/owners")
    public ModelAndView create(@RequestParam(required = false) String fullName,
                               @RequestParam(required = false) String phone,
                               @RequestParam(required = false) String email) {
        Owner owner = draft(fullName, phone, email);
        try {
            ownerService.create(owner);
            return new ModelAndView("redirect:/owners");
        } catch (ValidationException e) {
            return new ModelAndView("owners", pageModel(owner, e.getResult().getErrors()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/owners/{id}")
    public ModelAndView update(@PathVariable long id,
                               @RequestParam(required = false) String fullName,
                               @RequestParam(required = false) String phone,
                               @RequestParam(required = false) String email) {
        Owner owner = draft(fullName, phone, email).setId(id);
        try {
            ownerService.update(id, owner);
            return new ModelAndView("redirect:/owners");
        } catch (ValidationException e) {
            return new ModelAndView("owners", pageModel(owner, e.getResult().getErrors()), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/owners/delete")
    public String delete(@RequestParam long id) {
        ownerService.delete(id);
        return "redirect:/owners";
    }

    private static Owner draft(String fullName, String phone, String email) {
        return new Owner().setFullName(fullName).setPhone(phone)
                .setEmail(email == null || email.isBlank() ? null : email.trim());
    }

    private Map<String, Object> pageModel(Owner draft, Map<String, String> errors) {
        Map<String, Object> model = new HashMap<>();
        model.put("owner", draft);
        model.put("errors", errors);
        model.put("owners", ownerService.list());
        return model;
    }
}
