package com.workshop.geografia.service;

import com.workshop.geografia.domain.Pais;
import com.workshop.geografia.dto.PaisDto;
import com.workshop.geografia.exception.RecursoNoEncontradoException;
import com.workshop.geografia.mapper.GeografiaMapper;
import com.workshop.geografia.repository.PaisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaisService {

    private final PaisRepository repository;
    private final GeografiaMapper mapper;

    public PaisService(PaisRepository repository, GeografiaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<PaisDto> listar() {
        return repository.findAll().stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PaisDto obtener(Long id) {
        return mapper.toDto(buscar(id));
    }

    @Transactional
    public PaisDto crear(PaisDto dto) {
        Pais pais = new Pais();
        pais.setCodigo(dto.getCodigo().toUpperCase());
        pais.setNombre(dto.getNombre());
        return mapper.toDto(repository.save(pais));
    }

    @Transactional
    public PaisDto actualizar(Long id, PaisDto dto) {
        Pais pais = buscar(id);
        pais.setCodigo(dto.getCodigo().toUpperCase());
        pais.setNombre(dto.getNombre());
        return mapper.toDto(repository.save(pais));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    Pais buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("País", id));
    }
}
