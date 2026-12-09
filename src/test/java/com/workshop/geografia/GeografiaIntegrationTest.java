package com.workshop.geografia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prueba de caracterización de punta a punta: línea base de comportamiento antes de migrar. */
@SpringBootTest
@AutoConfigureMockMvc
class GeografiaIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void jerarquiaCompletaDesdeDatosSemilla() throws Exception {
        mvc.perform(get("/api/paises")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));
        mvc.perform(get("/api/paises/1/provincias")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(7)));
    }

    @Test
    void reporteJerarquicoIncluyeTodosLosNiveles() throws Exception {
        mvc.perform(get("/api/paises/1/reporte"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PAÍS: Costa Rica (CRI)")))
                .andExpect(content().string(containsString("Provincia: San José")))
                .andExpect(content().string(containsString("Cantón: Escazú")))
                .andExpect(content().string(containsString("Distrito: San Rafael")));
    }

    @Test
    void crearPaisDuplicadoRetorna409() throws Exception {
        String body = "{\"codigo\":\"CRI\",\"nombre\":\"Duplicado\"}";
        mvc.perform(post("/api/paises").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }
}
