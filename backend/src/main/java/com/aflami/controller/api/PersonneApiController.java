package com.aflami.controller.api;

import java.util.List;

import com.aflami.model.Personne;
import com.aflami.service.PersonneService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Lecture publique des personnes (acteurs/realisateurs), utilisee par la page
 * de detail film cote Angular (casting, realisateur).
 */
@RestController
@RequestMapping("/api/personnes")
public class PersonneApiController {

    @Autowired
    private PersonneService personneService;

    @GetMapping
    public List<Personne> getAllPersonnes() {
        return personneService.getListAll();
    }

    @GetMapping("/{id}")
    public Personne getPersonne(@PathVariable Long id) {
        return personneService.get(id);
    }
}
