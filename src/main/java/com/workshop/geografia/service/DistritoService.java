package com.workshop.geografia.service;

import com.workshop.geografia.domain.Distrito;
import com.workshop.geografia.domain.Canton;
import com.workshop.geografia.dto.DistritoDto;
import com.workshop.geografia.exception.RecursoNoEncontradoException;
import com.workshop.geografia.mapper.GeografiaMapper;
import com.workshop.geografia.repository.DistritoRepository;
import com.workshop.geografia.repository.CantonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DistritoService {

    private final DistritoRepository repository;
    private final CantonRepository cantonRepository;
    private final GeografiaMapper mapper;

    public DistritoService(DistritoRepository repository, CantonRepository cantonRepository, GeografiaMapper mapper) {
        this.repository = repository;
        this.cantonRepository = cantonRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<DistritoDto> listar() {
        return repository.findAll().stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DistritoDto> listarPorCanton(Long cantonId) {
        return repository.findByCantonIdOrderByNombre(cantonId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DistritoDto obtener(Long id) {
        return mapper.toDto(buscar(id));
    }

    @Transactional
    public DistritoDto crear(DistritoDto dto) {
        Distrito entidad = new Distrito();
        entidad.setNombre(dto.getNombre());
        entidad.setCanton(buscarCanton(dto.getCantonId()));
        return mapper.toDto(repository.save(entidad));
    }

    @Transactional
    public DistritoDto actualizar(Long id, DistritoDto dto) {
        Distrito entidad = buscar(id);
        entidad.setNombre(dto.getNombre());
        entidad.setCanton(buscarCanton(dto.getCantonId()));
        return mapper.toDto(repository.save(entidad));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Distrito buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Distrito", id));
    }

    private Canton buscarCanton(Long id) {
        return cantonRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cantón", id));
    }
}
