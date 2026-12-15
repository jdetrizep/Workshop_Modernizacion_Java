package com.workshop.geografia.controller;

import com.taller.jarvis.JarvisAuditLogger;
import com.taller.jarvis.JarvisResponse;
import com.taller.jarvis.JarvisService;
import com.workshop.geografia.dto.PaisDto;
import com.workshop.geografia.dto.ProvinciaDto;
import com.workshop.geografia.legacy.ReporteGeografico;
import com.workshop.geografia.service.PaisService;
import com.workshop.geografia.service.ProvinciaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/paises")
@JarvisService(modulo = "GEOGRAFIA")
public class PaisController extends JarvisAuditLogger {

    private final PaisService service;
    private final ProvinciaService provinciaService;
    private final ReporteGeografico reporte;

    public PaisController(PaisService service, ProvinciaService provinciaService, ReporteGeografico reporte) {
        this.service = service;
        this.provinciaService = provinciaService;
        this.reporte = reporte;
    }

    @GetMapping
    public List<PaisDto> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public PaisDto obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping("/{id}/auditoria")
    public JarvisResponse auditar(@PathVariable Long id) throws ReflectiveOperationException {
        PaisDto pais = service.obtener(id);
        registrarEventoLegacy("Consulta de pais: " + pais.getCodigo());
        return new JarvisResponse("OK", "Auditoria registrada para " + pais.getNombre());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaisDto crear(@Valid @RequestBody PaisDto dto) { return service.crear(dto); }

    @PutMapping("/{id}")
    public PaisDto actualizar(@PathVariable Long id, @Valid @RequestBody PaisDto dto) { return service.actualizar(id, dto); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }

    @GetMapping("/{id}/provincias")
    public List<ProvinciaDto> provincias(@PathVariable Long id) { return provinciaService.listarPorPais(id); }

    /** Reporte textual jerárquico País > Provincia > Cantón > Distrito. */
    @GetMapping(value = "/{id}/reporte", produces = "text/plain;charset=UTF-8")
    public String reporte(@PathVariable Long id) { return reporte.generar(id); }
}
