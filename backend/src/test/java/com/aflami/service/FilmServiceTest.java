package com.aflami.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.aflami.exception.ResourceNotFoundException;
import com.aflami.model.Film;

@SpringBootTest
@Transactional
class FilmServiceTest {

    @Autowired
    private FilmService filmService;

    @Test
    void savingAndFetchingAFilmRoundTrips() {
        Film film = new Film();
        film.setTitre("Test Film");
        film.setDuree(120);
        film.setAnnee(2024);

        Film saved = filmService.save(film);

        assertThat(saved.getId()).isNotNull();
        assertThat(filmService.get(saved.getId()).getTitre()).isEqualTo("Test Film");
    }

    @Test
    void gettingAMissingFilmThrowsResourceNotFound() {
        assertThatThrownBy(() -> filmService.get(999999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deletingAMissingFilmThrowsResourceNotFound() {
        assertThatThrownBy(() -> filmService.delete(999999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
