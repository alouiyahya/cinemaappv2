package com.aflami.controller.admin;

import com.aflami.model.Film;
import com.aflami.service.FilmService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controller ADMIN (Thymeleaf) : gere les vues HTML consultees par l'admin
 * dans le panel back-office. Chaque methode retourne un NOM DE VUE (String),
 * pas du JSON.
 */
@Controller
@RequestMapping("/admin/films")
public class FilmAdminController {

    @Autowired
    private FilmService filmService;

    // Liste des films (paginee) -> templates/admin/films/list.html
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") Integer page, Model model) {
        model.addAttribute("films", filmService.getList(page));
        return "admin/films/list";
    }

    // Formulaire d'ajout -> templates/admin/films/form.html
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("film", new Film());
        return "admin/films/form";
    }

    // Formulaire d'edition -> templates/admin/films/form.html
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("film", filmService.get(id));
        return "admin/films/form";
    }

    // Sauvegarde (creation ou modification) -> redirige vers la liste
    @PostMapping("/save")
    public String save(@ModelAttribute Film film) {
        filmService.save(film);
        return "redirect:/admin/films";
    }

    // Suppression -> redirige vers la liste
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        filmService.delete(id);
        return "redirect:/admin/films";
    }
}
