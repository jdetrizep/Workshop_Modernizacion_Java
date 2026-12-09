package com.workshop.geografia.service;

import com.workshop.geografia.domain.Provincia;
import com.workshop.geografia.domain.Pais;
import com.workshop.geografia.dto.ProvinciaDto;
import com.workshop.geografia.exception.RecursoNoEncontradoException;
import com.workshop.geografia.mapper.GeografiaMapper;
import com.workshop.geografia.repository.ProvinciaRepository;
import com.workshop.geografia.repository.PaisRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProvinciaService {

    private final ProvinciaRepository repository;
    private final PaisRepository paisRepository;
    private final GeografiaMapper mapper;

    public ProvinciaService(ProvinciaRepository repository, PaisRepository paisRepository, GeografiaMapper mapper) {
        this.repository = repository;
        this.paisRepository = paisRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ProvinciaDto> listar() {
        return repository.findAll().stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProvinciaDto> listarPorPais(Long paisId) {
        return repository.findByPaisIdOrderByNombre(paisId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProvinciaDto obtener(Long id) {
        return mapper.toDto(buscar(id));
    }

    @Transactional
    public ProvinciaDto crear(ProvinciaDto dto) {
        Provincia entidad = new Provincia();
        entidad.setNombre(dto.getNombre());
        entidad.setPais(buscarPais(dto.getPaisId()));
        return mapper.toDto(repository.save(entidad));
    }

    @Transactional
    public ProvinciaDto actualizar(Long id, ProvinciaDto dto) {
        Provincia entidad = buscar(id);
        entidad.setNombre(dto.getNombre());
        entidad.setPais(buscarPais(dto.getPaisId()));
        return mapper.toDto(repository.save(entidad));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Provincia buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Provincia", id));
    }

    private Pais buscarPais(Long id) {
        return paisRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("País", id));
    }
}
