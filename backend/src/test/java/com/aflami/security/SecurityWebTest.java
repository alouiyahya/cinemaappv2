package com.aflami.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginPageIsPubliclyReachable() throws Exception {
        mockMvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void adminAreaRedirectsToLoginWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminAreaIsReachableForAnAdmin() throws Exception {
        mockMvc.perform(get("/admin")).andExpect(status().isOk());
    }

    @Test
    void publicApiReadIsAccessibleWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/films")).andExpect(status().isOk());
    }

    @Test
    void apiWriteIsRejectedWithoutAuthentication() throws Exception {
        mockMvc.perform(post("/api/films")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"X\",\"duree\":90,\"annee\":2024}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userEndpointIsNotPubliclyExposed() throws Exception {
        // Spring Data REST est desactive : aucun /api/users auto-expose (ex-faille de securite).
        mockMvc.perform(get("/api/users")).andExpect(status().isNotFound());
    }
}
