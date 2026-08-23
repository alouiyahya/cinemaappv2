package com.aflami.controller.admin;

import com.aflami.model.Personne;
import com.aflami.service.NationaliteService;
import com.aflami.service.PersonneService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/personnes")
public class PersonneAdminController {

    @Autowired
    private PersonneService personneService;

    @Autowired
    private NationaliteService nationaliteService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") Integer page, Model model) {
        model.addAttribute("personnes", personneService.getList(page));
        return "admin/personnes/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("personne", new Personne());
        addReferenceData(model);
        return "admin/personnes/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("personne", personneService.get(id));
        addReferenceData(model);
        return "admin/personnes/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Personne personne,
                        @RequestParam(required = false) Long nationaliteId,
                        RedirectAttributes redirectAttributes) {
        boolean isNew = personne.getId() == null;
        personne.setNationalite(nationaliteId != null ? nationaliteService.get(nationaliteId) : null);
        personneService.save(personne);
        redirectAttributes.addFlashAttribute("success", isNew ? "Personne ajoutee." : "Personne modifiee.");
        return "redirect:/admin/personnes";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            personneService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Personne supprimee.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Impossible de supprimer : cette personne est encore associee a un film (acteur ou realisateur).");
        }
        return "redirect:/admin/personnes";
    }

    private void addReferenceData(Model model) {
        model.addAttribute("nationalites", nationaliteService.getListAll());
        model.addAttribute("typesPersonne", Personne.TypePersonne.values());
    }
}
