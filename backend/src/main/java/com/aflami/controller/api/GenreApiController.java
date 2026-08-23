package com.aflami.controller.api;

import java.util.List;

import com.aflami.model.Genre;
import com.aflami.service.GenreService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Lecture publique des genres, utilisee par Angular pour filtrer le catalogue.
 * L'ecriture (creation/edition/suppression) reste geree uniquement par l'admin Thymeleaf.
 */
@RestController
@RequestMapping("/api/genres")
public class GenreApiController {

    @Autowired
    private GenreService genreService;

    @GetMapping
    public List<Genre> getAllGenres() {
        return genreService.getListAll();
    }

    @GetMapping("/{id}")
    public Genre getGenre(@PathVariable Long id) {
        return genreService.get(id);
    }
}
