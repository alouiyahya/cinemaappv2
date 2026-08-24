package com.aflami.admin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Rend effectivement chaque page de liste admin (pas juste un test de compilation) :
 * une erreur de balisage Thymeleaf (ex: div/table mal imbriques) ne se voit qu'au
 * rendu, jamais a la compilation Java.
 */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class AdminPagesRenderTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {
            "/admin",
            "/admin/films",
            "/admin/genres",
            "/admin/nationalites",
            "/admin/salles",
            "/admin/seances",
            "/admin/personnes",
            "/admin/medias"
    })
    void listPageRendersSuccessfully(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isOk());
    }

    @Test
    void filmCreateFormRendersSuccessfully() throws Exception {
        mockMvc.perform(get("/admin/films/new")).andExpect(status().isOk());
    }

    @Test
    void seanceCreateFormRendersSuccessfully() throws Exception {
        mockMvc.perform(get("/admin/seances/new")).andExpect(status().isOk());
    }

    @Test
    void personneCreateFormRendersSuccessfully() throws Exception {
        mockMvc.perform(get("/admin/personnes/new")).andExpect(status().isOk());
    }

    @Test
    void mediaCreateFormRendersSuccessfully() throws Exception {
        mockMvc.perform(get("/admin/medias/new")).andExpect(status().isOk());
    }
}
