package com.aflami.controller.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.aflami.model.Film;
import com.aflami.service.FilmService;

@SpringBootTest
@AutoConfigureMockMvc
class FilmApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FilmService filmService;

    @Test
    void getAllFilmsReturnsJsonArray() throws Exception {
        Film film = new Film();
        film.setTitre("Un film de test");
        film.setDuree(100);
        film.setAnnee(2023);
        filmService.save(film);

        mockMvc.perform(get("/api/films"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titre").exists());
    }

    @Test
    void gettingAMissingFilmReturns404WithMessage() throws Exception {
        mockMvc.perform(get("/api/films/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }
}
