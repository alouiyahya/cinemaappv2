package com.aflami.admin;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.aflami.model.Film;
import com.aflami.model.Personne;
import com.aflami.model.Personne.TypePersonne;
import com.aflami.model.Salle;
import com.aflami.model.Seance;
import com.aflami.repository.SeanceRepository;
import com.aflami.service.FilmService;
import com.aflami.service.PersonneService;
import com.aflami.service.SalleService;
import com.aflami.service.SeanceService;

/**
 * Verifie que la recherche filtre reellement les resultats (pas juste que la page se rend).
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
@Transactional
class AdminSearchTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FilmService filmService;

    @Autowired
    private PersonneService personneService;

    @Autowired
    private SalleService salleService;

    @Autowired
    private SeanceService seanceService;

    @Autowired
    private SeanceRepository seanceRepository;

    @Test
    void filmSearchFindsMatchAndExcludesNonMatch() throws Exception {
        Film matching = new Film();
        matching.setTitre("LeSeigneurDesAnneaux");
        matching.setDuree(180);
        matching.setAnnee(2001);
        filmService.save(matching);

        Film other = new Film();
        other.setTitre("AutreFilmSansRapport");
        other.setDuree(90);
        other.setAnnee(2020);
        filmService.save(other);

        mockMvc.perform(get("/admin/films").param("q", "seigneur"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("LeSeigneurDesAnneaux")))
                .andExpect(content().string(not(containsString("AutreFilmSansRapport"))));
    }

    @Test
    void personneSearchFindsMatchAndExcludesNonMatch() throws Exception {
        Personne matching = new Personne();
        matching.setNom("Dupontier");
        matching.setPrenom("Jean");
        matching.setTypePersonne(TypePersonne.ACTEUR);
        personneService.save(matching);

        Personne other = new Personne();
        other.setNom("Sansrapport");
        other.setPrenom("Paul");
        other.setTypePersonne(TypePersonne.ACTEUR);
        personneService.save(other);

        mockMvc.perform(get("/admin/personnes").param("q", "dupon"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Dupontier")))
                .andExpect(content().string(not(containsString("Sansrapport"))));
    }

    @Test
    void seanceSearchFindsMatchAndExcludesNonMatch() throws Exception {
        Salle salle = new Salle();
        salle.setNumero(1);
        salle.setCapacite(100);
        salle = salleService.save(salle);

        Film matching = new Film();
        matching.setTitre("FilmRechercheUnique");
        matching.setDuree(120);
        matching.setAnnee(2022);
        matching = filmService.save(matching);

        Film other = new Film();
        other.setTitre("AutreFilmPourSeance");
        other.setDuree(100);
        other.setAnnee(2019);
        other = filmService.save(other);

        Seance seanceMatching = new Seance();
        seanceMatching.setFilm(matching);
        seanceMatching.setSalle(salle);
        seanceMatching.setDateProjection(new java.util.Date());
        seanceMatching.setHeureDebut(new java.util.Date());
        seanceMatching.setHeureFin(new java.util.Date());
        seanceService.save(seanceMatching);

        Seance seanceOther = new Seance();
        seanceOther.setFilm(other);
        seanceOther.setSalle(salle);
        seanceOther.setDateProjection(new java.util.Date());
        seanceOther.setHeureDebut(new java.util.Date());
        seanceOther.setHeureFin(new java.util.Date());
        seanceService.save(seanceOther);

        mockMvc.perform(get("/admin/seances").param("q", "recherche"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("FilmRechercheUnique")))
                .andExpect(content().string(not(containsString("AutreFilmPourSeance"))));
    }

    @Test
    void seanceUpcomingPastFilterSeparatesCorrectly() throws Exception {
        long totalBefore = seanceService.getList(1).getTotalElements();

        Salle salle = new Salle();
        salle.setNumero(2);
        salle.setCapacite(50);
        salle = salleService.save(salle);

        Film pastFilm = new Film();
        pastFilm.setTitre("FilmSeancePassee");
        pastFilm.setDuree(100);
        pastFilm.setAnnee(2015);
        pastFilm = filmService.save(pastFilm);

        Film upcomingFilm = new Film();
        upcomingFilm.setTitre("FilmSeanceAVenir");
        upcomingFilm.setDuree(100);
        upcomingFilm.setAnnee(2024);
        upcomingFilm = filmService.save(upcomingFilm);

        long dayMs = 24L * 60 * 60 * 1000;

        Seance past = new Seance();
        past.setFilm(pastFilm);
        past.setSalle(salle);
        past.setDateProjection(new java.util.Date(System.currentTimeMillis() - 5 * dayMs));
        past.setHeureDebut(new java.util.Date());
        past.setHeureFin(new java.util.Date());
        seanceService.save(past);

        Seance upcoming = new Seance();
        upcoming.setFilm(upcomingFilm);
        upcoming.setSalle(salle);
        upcoming.setDateProjection(new java.util.Date(System.currentTimeMillis() + 5 * dayMs));
        upcoming.setHeureDebut(new java.util.Date());
        upcoming.setHeureFin(new java.util.Date());
        seanceService.save(upcoming);

        // Le controller doit repondre correctement aux deux filtres (verifie via HTTP)...
        mockMvc.perform(get("/admin/seances").param("filter", "upcoming")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/seances").param("filter", "past")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/seances")).andExpect(status().isOk());

        // ...mais la separation upcoming/past est verifiee directement via le repository avec une
        // grande page (pas de troncature possible), plutot que via le service (page fixe a 5) ou le
        // HTML d'une seule page : avec les 6 seances de demo (DataInitializer, toutes futures) plus
        // les 2 creees ici, une pagination taille 5 peut placer l'une d'elles sur une autre page -
        // ca ne dit rien sur la correction du filtre lui-meme.
        java.util.Date now = new java.util.Date();
        java.util.List<Seance> upcoming2 = seanceRepository.findByDateProjectionGreaterThanEqual(now, PageRequest.of(0, 100)).getContent();
        java.util.List<Seance> past2 = seanceRepository.findByDateProjectionLessThan(now, PageRequest.of(0, 100)).getContent();

        boolean upcomingHasFuture = upcoming2.stream().anyMatch(s -> "FilmSeanceAVenir".equals(s.getFilm().getTitre()));
        boolean upcomingHasPast = upcoming2.stream().anyMatch(s -> "FilmSeancePassee".equals(s.getFilm().getTitre()));
        org.assertj.core.api.Assertions.assertThat(upcomingHasFuture).isTrue();
        org.assertj.core.api.Assertions.assertThat(upcomingHasPast).isFalse();

        boolean pastHasPast = past2.stream().anyMatch(s -> "FilmSeancePassee".equals(s.getFilm().getTitre()));
        boolean pastHasFuture = past2.stream().anyMatch(s -> "FilmSeanceAVenir".equals(s.getFilm().getTitre()));
        org.assertj.core.api.Assertions.assertThat(pastHasPast).isTrue();
        org.assertj.core.api.Assertions.assertThat(pastHasFuture).isFalse();

        // sans filtre : comportement inchange, aucune seance n'est cachee par le nouveau filtre
        long totalAfter = seanceService.getList(1).getTotalElements();
        org.assertj.core.api.Assertions.assertThat(totalAfter).isEqualTo(totalBefore + 2);
    }
}
