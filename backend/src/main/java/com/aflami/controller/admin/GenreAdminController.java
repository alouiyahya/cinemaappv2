package com.aflami.controller.admin;

import com.aflami.model.Genre;
import com.aflami.service.GenreService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/genres")
public class GenreAdminController {

    @Autowired
    private GenreService genreService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") Integer page, Model model) {
        model.addAttribute("genres", genreService.getList(page));
        return "admin/genres/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("genre", new Genre());
        return "admin/genres/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("genre", genreService.get(id));
        return "admin/genres/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Genre genre, Model model, RedirectAttributes redirectAttributes) {
        if (!StringUtils.hasText(genre.getLibelle())) {
            model.addAttribute("error", "Le libelle est obligatoire.");
            return "admin/genres/form";
        }

        boolean isNew = genre.getId() == null;
        genreService.save(genre);
        redirectAttributes.addFlashAttribute("success", isNew ? "Genre ajoute." : "Genre modifie.");
        return "redirect:/admin/genres";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            genreService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Genre supprime.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer : ce genre est encore utilise par des films.");
        }
        return "redirect:/admin/genres";
    }
}
