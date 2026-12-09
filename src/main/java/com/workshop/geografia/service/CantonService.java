package com.workshop.geografia.service;

import com.workshop.geografia.domain.Canton;
import com.workshop.geografia.domain.Provincia;
import com.workshop.geografia.dto.CantonDto;
import com.workshop.geografia.exception.RecursoNoEncontradoException;
import com.workshop.geografia.mapper.GeografiaMapper;
import com.workshop.geografia.repository.CantonRepository;
import com.workshop.geografia.repository.ProvinciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CantonService {

    private final CantonRepository repository;
    private final ProvinciaRepository provinciaRepository;
    private final GeografiaMapper mapper;

    public CantonService(CantonRepository repository, ProvinciaRepository provinciaRepository, GeografiaMapper mapper) {
        this.repository = repository;
        this.provinciaRepository = provinciaRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CantonDto> listar() {
        return repository.findAll().stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CantonDto> listarPorProvincia(Long provinciaId) {
        return repository.findByProvinciaIdOrderByNombre(provinciaId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CantonDto obtener(Long id) {
        return mapper.toDto(buscar(id));
    }

    @Transactional
    public CantonDto crear(CantonDto dto) {
        Canton entidad = new Canton();
        entidad.setNombre(dto.getNombre());
        entidad.setProvincia(buscarProvincia(dto.getProvinciaId()));
        return mapper.toDto(repository.save(entidad));
    }

    @Transactional
    public CantonDto actualizar(Long id, CantonDto dto) {
        Canton entidad = buscar(id);
        entidad.setNombre(dto.getNombre());
        entidad.setProvincia(buscarProvincia(dto.getProvinciaId()));
        return mapper.toDto(repository.save(entidad));
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Canton buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cantón", id));
    }

    private Provincia buscarProvincia(Long id) {
        return provinciaRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Provincia", id));
    }
}
