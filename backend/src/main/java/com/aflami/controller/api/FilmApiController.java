package com.aflami.controller.api;

import com.aflami.model.Film;
import com.aflami.model.Seance;
import com.aflami.service.FilmService;
import com.aflami.service.SeanceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller API (REST) : expose les films en JSON pour le frontend Angular.
 * Chaque methode retourne directement un objet / une liste (@RestController),
 * Spring se charge de le convertir en JSON.
 */
@RestController
@RequestMapping("/api/films")
public class FilmApiController {

    @Autowired
    private FilmService filmService;

    @Autowired
    private SeanceService seanceService;

    // GET /api/films -> liste complete des films
    @GetMapping
    public List<Film> getAllFilms() {
        return filmService.getListAll();
    }

    // GET /api/films/{id} -> details d'un film
    @GetMapping("/{id}")
    public Film getFilm(@PathVariable Long id) {
        return filmService.get(id);
    }

    // POST /api/films -> creer un film (si besoin cote client, sinon reserve a l'admin)
    @PostMapping
    public Film createFilm(@RequestBody Film film) {
        return filmService.save(film);
    }

    // PUT /api/films/{id} -> modifier un film
    @PutMapping("/{id}")
    public Film updateFilm(@PathVariable Long id, @RequestBody Film film) {
        film.setId(id);
        return filmService.update(film);
    }

    // GET /api/films/{id}/seances -> seances (horaires) du film, pour la page de detail Angular
    @GetMapping("/{id}/seances")
    public List<Seance> getSeancesForFilm(@PathVariable Long id) {
        filmService.get(id); // 404 si le film n'existe pas
        return seanceService.getSeancesForFilm(id);
    }

    // DELETE /api/films/{id} -> supprimer un film
    @DeleteMapping("/{id}")
    public void deleteFilm(@PathVariable Long id) {
        filmService.delete(id);
    }
}
