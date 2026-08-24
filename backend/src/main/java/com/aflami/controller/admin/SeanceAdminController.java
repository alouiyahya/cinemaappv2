package com.aflami.controller.admin;

import com.aflami.model.Seance;
import com.aflami.service.FilmService;
import com.aflami.service.SalleService;
import com.aflami.service.SeanceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Comme pour les films, le film et la salle d'une seance sont resolus explicitement
 * via leur service (par id) plutot que par binding imbrique Spring (*{film.id}) :
 * plus simple a auditer, evite toute ambiguite de merge JPA.
 */
@Controller
@RequestMapping("/admin/seances")
public class SeanceAdminController {

    @Autowired
    private SeanceService seanceService;

    @Autowired
    private FilmService filmService;

    @Autowired
    private SalleService salleService;

    // filter absent -> comportement inchange (toutes les seances). "upcoming"/"past" sont
    // des vues additionnelles, activees uniquement si l'admin clique sur le bouton correspondant.
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") Integer page,
                        @RequestParam(required = false) String q,
                        @RequestParam(required = false) String filter,
                        Model model) {
        Page<Seance> seances;
        if (StringUtils.hasText(q)) {
            seances = seanceService.search(q, page);
        } else if ("upcoming".equals(filter)) {
            seances = seanceService.getUpcoming(page);
        } else if ("past".equals(filter)) {
            seances = seanceService.getPast(page);
        } else {
            seances = seanceService.getList(page);
        }
        model.addAttribute("seances", seances);
        model.addAttribute("q", q);
        model.addAttribute("filter", filter);
        return "admin/seances/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("seance", new Seance());
        addReferenceData(model);
        return "admin/seances/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("seance", seanceService.get(id));
        addReferenceData(model);
        return "admin/seances/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Seance seance,
                        @RequestParam Long filmId,
                        @RequestParam Long salleId,
                        RedirectAttributes redirectAttributes) {
        boolean isNew = seance.getId() == null;
        seance.setFilm(filmService.get(filmId));
        seance.setSalle(salleService.get(salleId));
        seanceService.save(seance);
        redirectAttributes.addFlashAttribute("success", isNew ? "Seance ajoutee." : "Seance modifiee.");
        return "redirect:/admin/seances";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            seanceService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Seance supprimee.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer cette seance.");
        }
        return "redirect:/admin/seances";
    }

    private void addReferenceData(Model model) {
        model.addAttribute("films", filmService.getListAll());
        model.addAttribute("salles", salleService.getListAll());
    }
}
