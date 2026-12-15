package com.workshop.geografia.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taller.jarvis.JarvisService;
import com.workshop.geografia.dto.PaisDto;
import com.workshop.geografia.exception.RecursoNoEncontradoException;
import com.workshop.geografia.legacy.ReporteGeografico;
import com.workshop.geografia.service.PaisService;
import com.workshop.geografia.service.ProvinciaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaisController.class)
class PaisControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PaisService service;

    @MockBean
    private ProvinciaService provinciaService;

    @MockBean
    private ReporteGeografico reporte;

    @Test
    void listarRetorna200() throws Exception {
        when(service.listar()).thenReturn(Collections.singletonList(new PaisDto(1L, "CRI", "Costa Rica")));

        mvc.perform(get("/api/paises"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("CRI"));
    }

    @Test
    void crearConDatosInvalidosRetorna400() throws Exception {
        mvc.perform(post("/api/paises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaisDto(null, "X", ""))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void obtenerInexistenteRetorna404() throws Exception {
        when(service.obtener(5L)).thenThrow(new RecursoNoEncontradoException("País", 5L));

        mvc.perform(get("/api/paises/5"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void crearValidoRetorna201() throws Exception {
        when(service.crear(any(PaisDto.class))).thenReturn(new PaisDto(2L, "PAN", "Panamá"));

        mvc.perform(post("/api/paises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PaisDto(null, "PAN", "Panamá"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void auditarPaisRetornaRespuestaJarvis() throws Exception {
        assertEquals("GEOGRAFIA", PaisController.class.getAnnotation(JarvisService.class).modulo());
        when(service.obtener(1L)).thenReturn(new PaisDto(1L, "CRI", "Costa Rica"));

        mvc.perform(post("/api/paises/1/auditoria"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value("OK"))
                .andExpect(jsonPath("$.mensaje").value("Auditoria registrada para Costa Rica"));
    }
}
