package com.workshop.geografia.controller;

import com.workshop.geografia.dto.DistritoDto;
import com.workshop.geografia.service.DistritoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/distritos")
public class DistritoController {

    private final DistritoService service;

    public DistritoController(DistritoService service) {
        this.service = service;
    }

    @GetMapping
    public List<DistritoDto> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public DistritoDto obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DistritoDto crear(@Valid @RequestBody DistritoDto dto) { return service.crear(dto); }

    @PutMapping("/{id}")
    public DistritoDto actualizar(@PathVariable Long id, @Valid @RequestBody DistritoDto dto) { return service.actualizar(id, dto); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}
