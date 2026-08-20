package com.aflami.controller.admin;

import com.aflami.model.Salle;
import com.aflami.service.SalleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/salles")
public class SalleAdminController {

    @Autowired
    private SalleService salleService;

    // عرض لائحة الصالات -> templates/admin/salles/list.html
    @GetMapping
    public String list(Model model) {
        // تم تغيير findAll إلى getListAll (أو الدالة المتوفرة عندك في SalleService)
        model.addAttribute("salles", salleService.getListAll()); 
        return "admin/salles/list";
    }

    // فورم إضافة صالة جديدة -> templates/admin/salles/form.html
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("salle", new Salle());
        return "admin/salles/form";
    }

    // فورم التعديل
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("salle", salleService.get(id));
        return "admin/salles/form";
    }

    // الحفظ (إضافة أو تعديل)
    @PostMapping("/save")
    public String save(@ModelAttribute Salle salle) {
        salleService.save(salle);
        return "redirect:/admin/salles";
    }

    // الحذف
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        salleService.delete(id);
        return "redirect:/admin/salles";
    }
}