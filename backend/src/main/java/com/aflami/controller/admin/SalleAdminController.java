package com.aflami.controller.admin;

import com.aflami.model.Salle;
import com.aflami.service.SalleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/salles")
public class SalleAdminController {

    @Autowired
    private SalleService salleService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") Integer page, Model model) {
        model.addAttribute("salles", salleService.getList(page));
        return "admin/salles/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("salle", new Salle());
        return "admin/salles/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("salle", salleService.get(id));
        return "admin/salles/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Salle salle, Model model, RedirectAttributes redirectAttributes) {
        List<String> errors = new ArrayList<>();
        if (salle.getNumero() <= 0) {
            errors.add("Le numero de salle doit etre superieur a 0.");
        }
        if (salle.getCapacite() <= 0) {
            errors.add("La capacite doit etre superieure a 0.");
        }
        if (!errors.isEmpty()) {
            model.addAttribute("error", String.join(" ", errors));
            return "admin/salles/form";
        }

        boolean isNew = salle.getId() == null;
        salleService.save(salle);
        redirectAttributes.addFlashAttribute("success", isNew ? "Salle ajoutee." : "Salle modifiee.");
        return "redirect:/admin/salles";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            salleService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Salle supprimee.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer : des seances sont encore programmees dans cette salle.");
        }
        return "redirect:/admin/salles";
    }
}
