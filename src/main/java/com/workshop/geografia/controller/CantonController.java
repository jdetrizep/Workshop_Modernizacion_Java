package com.workshop.geografia.controller;

import com.workshop.geografia.dto.CantonDto;
import com.workshop.geografia.dto.DistritoDto;
import com.workshop.geografia.service.DistritoService;
import com.workshop.geografia.service.CantonService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/cantones")
public class CantonController {

    private final CantonService service;
    private final DistritoService hijoService;

    public CantonController(CantonService service, DistritoService hijoService) {
        this.service = service;
        this.hijoService = hijoService;
    }

    @GetMapping
    public List<CantonDto> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public CantonDto obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CantonDto crear(@Valid @RequestBody CantonDto dto) { return service.crear(dto); }

    @PutMapping("/{id}")
    public CantonDto actualizar(@PathVariable Long id, @Valid @RequestBody CantonDto dto) { return service.actualizar(id, dto); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }

    @GetMapping("/{id}/distritos")
    public List<DistritoDto> distritos(@PathVariable Long id) { return hijoService.listarPorCanton(id); }
}
