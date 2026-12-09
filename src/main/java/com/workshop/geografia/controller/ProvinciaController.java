package com.workshop.geografia.controller;

import com.workshop.geografia.dto.ProvinciaDto;
import com.workshop.geografia.dto.CantonDto;
import com.workshop.geografia.service.CantonService;
import com.workshop.geografia.service.ProvinciaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/provincias")
public class ProvinciaController {

    private final ProvinciaService service;
    private final CantonService hijoService;

    public ProvinciaController(ProvinciaService service, CantonService hijoService) {
        this.service = service;
        this.hijoService = hijoService;
    }

    @GetMapping
    public List<ProvinciaDto> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public ProvinciaDto obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProvinciaDto crear(@Valid @RequestBody ProvinciaDto dto) { return service.crear(dto); }

    @PutMapping("/{id}")
    public ProvinciaDto actualizar(@PathVariable Long id, @Valid @RequestBody ProvinciaDto dto) { return service.actualizar(id, dto); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }

    @GetMapping("/{id}/cantones")
    public List<CantonDto> cantones(@PathVariable Long id) { return hijoService.listarPorProvincia(id); }
}
