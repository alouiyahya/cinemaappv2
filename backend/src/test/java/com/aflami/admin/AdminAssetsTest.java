package com.aflami.admin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifie que les assets webjars version-less references par les templates (base.html, login.html)
 * se resolvent reellement en 200. Sans org.webjars:webjars-locator-core sur le classpath, Spring
 * ne peut pas faire correspondre une URL version-less (/webjars/bootstrap/css/...) au chemin reel
 * dans le jar (/webjars/bootstrap/4.6.0/css/...), et ces requetes 404 silencieusement - ce qui
 * explique un rendu admin totalement non stylise sans qu'aucune erreur ne soit visible cote serveur.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AdminAssetsTest {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {
            "/webjars/bootstrap/css/bootstrap.min.css",
            "/webjars/bootstrap/js/bootstrap.bundle.min.js",
            "/webjars/AdminLTE/dist/css/adminlte.min.css",
            "/webjars/AdminLTE/dist/js/adminlte.min.js",
            "/webjars/font-awesome/css/font-awesome.min.css",
            "/webjars/jquery/jquery.min.js",
            "/css/admin-theme.css"
    })
    void webjarAssetReferencedByTemplatesResolves(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isOk());
    }
}
