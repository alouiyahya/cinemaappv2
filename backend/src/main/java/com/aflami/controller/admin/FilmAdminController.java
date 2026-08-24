package com.aflami.controller.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.aflami.model.Film;
import com.aflami.model.Personne;
import com.aflami.model.Personne.TypePersonne;
import com.aflami.service.FilmService;
import com.aflami.service.GenreService;
import com.aflami.service.NationaliteService;
import com.aflami.service.PersonneService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller ADMIN (Thymeleaf) : gere les vues HTML consultees par l'admin
 * dans le panel back-office. Chaque methode retourne un NOM DE VUE (String),
 * pas du JSON.
 *
 * Le formulaire ne poste que les champs qu'il edite reellement (titre, synopsis,
 * duree, annee, genre/nationalite/realisateur/acteurs). L'entite existante est
 * chargee puis modifiee champ par champ : les medias et les seances du film ne
 * sont jamais touches par cette methode, donc jamais ecrases par une edition.
 */
@Controller
@RequestMapping("/admin/films")
public class FilmAdminController {

    @Autowired
    private FilmService filmService;

    @Autowired
    private GenreService genreService;

    @Autowired
    private NationaliteService nationaliteService;

    @Autowired
    private PersonneService personneService;

    // Liste des films (paginee, recherche optionnelle par titre) -> templates/admin/films/list.html
    @GetMapping
    public String list(@RequestParam(defaultValue = "1") Integer page,
                        @RequestParam(required = false) String q,
                        Model model) {
        model.addAttribute("films", StringUtils.hasText(q) ? filmService.search(q, page) : filmService.getList(page));
        model.addAttribute("q", q);
        return "admin/films/list";
    }

    // Formulaire d'ajout -> templates/admin/films/form.html
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("film", new Film());
        addReferenceData(model);
        return "admin/films/form";
    }

    // Formulaire d'edition -> templates/admin/films/form.html
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("film", filmService.get(id));
        addReferenceData(model);
        return "admin/films/form";
    }

    // Sauvegarde (creation ou modification) -> redirige vers la liste
    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                        @RequestParam String titre,
                        @RequestParam(required = false) String synopsis,
                        @RequestParam int duree,
                        @RequestParam int annee,
                        @RequestParam(required = false) Long genreId,
                        @RequestParam(required = false) Long nationaliteId,
                        @RequestParam(required = false) Long realisateurId,
                        @RequestParam(required = false) List<Long> acteurIds,
                        Model model,
                        RedirectAttributes redirectAttributes) {

        // Film existant charge tel quel (medias/seances/addedDate conserves), ou nouveau film vierge
        Film film = (id != null) ? filmService.get(id) : new Film();

        film.setTitre(titre);
        film.setSynopsis(synopsis);
        film.setDuree(duree);
        film.setAnnee(annee);
        film.setGenre(genreId != null ? genreService.get(genreId) : null);
        film.setNationalite(nationaliteId != null ? nationaliteService.get(nationaliteId) : null);
        film.setRealisateur(realisateurId != null ? personneService.get(realisateurId) : null);
        film.setActeurs(acteurIds != null ? personneService.getByIds(acteurIds) : new ArrayList<>());

        List<String> errors = new ArrayList<>();
        if (!StringUtils.hasText(titre)) {
            errors.add("Le titre est obligatoire.");
        }
        if (duree <= 0) {
            errors.add("La duree doit etre superieure a 0.");
        }
        if (!errors.isEmpty()) {
            model.addAttribute("film", film);
            model.addAttribute("error", String.join(" ", errors));
            addReferenceData(model);
            return "admin/films/form";
        }

        filmService.save(film);
        redirectAttributes.addFlashAttribute("success", id != null ? "Film modifie avec succes." : "Film ajoute avec succes.");
        return "redirect:/admin/films";
    }

    // Suppression -> redirige vers la liste (POST + CSRF, pas un lien GET)
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            filmService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Film supprime.");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Impossible de supprimer ce film : des seances y sont encore liees.");
        }
        return "redirect:/admin/films";
    }

    private void addReferenceData(Model model) {
        List<Personne> personnes = personneService.getListAll();
        model.addAttribute("genres", genreService.getListAll());
        model.addAttribute("nationalites", nationaliteService.getListAll());
        model.addAttribute("realisateurs", personnes.stream()
                .filter(p -> p.getTypePersonne() == TypePersonne.REALISATEUR)
                .collect(Collectors.toList()));
        model.addAttribute("acteursDisponibles", personnes.stream()
                .filter(p -> p.getTypePersonne() == TypePersonne.ACTEUR)
                .collect(Collectors.toList()));
    }
}
