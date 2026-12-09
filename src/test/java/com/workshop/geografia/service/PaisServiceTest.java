package com.workshop.geografia.service;

import com.workshop.geografia.domain.Pais;
import com.workshop.geografia.dto.PaisDto;
import com.workshop.geografia.exception.RecursoNoEncontradoException;
import com.workshop.geografia.mapper.GeografiaMapper;
import com.workshop.geografia.repository.PaisRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaisServiceTest {

    @Mock
    private PaisRepository repository;

    @Spy
    private GeografiaMapper mapper = new GeografiaMapper();

    @InjectMocks
    private PaisService service;

    private Pais pais(Long id, String codigo, String nombre) {
        Pais p = new Pais();
        p.setId(id);
        p.setCodigo(codigo);
        p.setNombre(nombre);
        return p;
    }

    @Test
    void listarDevuelveDtos() {
        when(repository.findAll()).thenReturn(Collections.singletonList(pais(1L, "CRI", "Costa Rica")));

        assertEquals(1, service.listar().size());
        assertEquals("CRI", service.listar().get(0).getCodigo());
    }

    @Test
    void crearNormalizaCodigoAMayusculas() {
        when(repository.save(any(Pais.class))).thenAnswer(inv -> {
            Pais p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        PaisDto creado = service.crear(new PaisDto(null, "nic", "Nicaragua"));

        assertEquals(10L, creado.getId());
        assertEquals("NIC", creado.getCodigo());
    }

    @Test
    void obtenerInexistenteLanzaExcepcion() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> service.obtener(99L));
    }

    @Test
    void eliminarBuscaYBorra() {
        Pais p = pais(1L, "CRI", "Costa Rica");
        when(repository.findById(1L)).thenReturn(Optional.of(p));

        service.eliminar(1L);

        verify(repository).delete(p);
    }
}
