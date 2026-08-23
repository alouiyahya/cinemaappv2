package com.aflami.controller.api;

import java.util.List;

import com.aflami.model.Seance;
import com.aflami.service.SeanceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Lecture publique des seances (horaires), utilisee par la page "Showtimes" Angular.
 * L'ecriture reste geree uniquement par l'admin Thymeleaf (SeanceAdminController).
 */
@RestController
@RequestMapping("/api/seances")
public class SeanceApiController {

    @Autowired
    private SeanceService seanceService;

    @GetMapping
    public List<Seance> getAllSeances() {
        return seanceService.getAllOrderedByDate();
    }

    @GetMapping("/{id}")
    public Seance getSeance(@PathVariable Long id) {
        return seanceService.get(id);
    }
}
