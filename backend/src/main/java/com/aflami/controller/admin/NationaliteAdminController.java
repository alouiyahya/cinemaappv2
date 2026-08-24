package com.aflami.controller.admin;

import com.aflami.model.Nationalite;
import com.aflami.service.NationaliteService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/nationalites")
public class NationaliteAdminController {

    @Autowired
    private NationaliteService nationaliteService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") Integer page, Model model) {
        model.addAttribute("nationalites", nationaliteService.getList(page));
        return "admin/nationalites/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("nationalite", new Nationalite());
        return "admin/nationalites/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("nationalite", nationaliteService.get(id));
        return "admin/nationalites/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Nationalite nationalite, Model model, RedirectAttributes redirectAttributes) {
        if (!StringUtils.hasText(nationalite.getLibelle())) {
            model.addAttribute("error", "Le libelle est obligatoire.");
            return "admin/nationalites/form";
        }

        boolean isNew = nationalite.getId() == null;
        nationaliteService.save(nationalite);
        redirectAttributes.addFlashAttribute("success", isNew ? "Nationalite ajoutee." : "Nationalite modifiee.");
        return "redirect:/admin/nationalites";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            nationaliteService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Nationalite supprimee.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer : cette nationalite est encore utilisee.");
        }
        return "redirect:/admin/nationalites";
    }
}
