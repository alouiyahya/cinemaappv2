package com.aflami.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.aflami.service.FilmService;
import com.aflami.service.GenreService;
import com.aflami.service.NationaliteService;
import com.aflami.service.PersonneService;
import com.aflami.service.SalleService;
import com.aflami.service.SeanceService;

/**
 * Tableau de bord admin : compte reel des entites (pas de statistiques inventees).
 */
@Controller
public class AdminDashboardController {

    @Autowired
    private FilmService filmService;

    @Autowired
    private GenreService genreService;

    @Autowired
    private SalleService salleService;

    @Autowired
    private SeanceService seanceService;

    @Autowired
    private PersonneService personneService;

    @Autowired
    private NationaliteService nationaliteService;

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("nbFilms", filmService.getListAll().size());
        model.addAttribute("nbGenres", genreService.getListAll().size());
        model.addAttribute("nbSalles", salleService.getListAll().size());
        model.addAttribute("nbSeances", seanceService.getListAll().size());
        model.addAttribute("nbPersonnes", personneService.getListAll().size());
        model.addAttribute("nbNationalites", nationaliteService.getListAll().size());
        model.addAttribute("recentFilms", filmService.getRecent());
        model.addAttribute("upcomingSeances", seanceService.getUpcoming(1).getContent());
        return "admin/dashboard";
    }
}
