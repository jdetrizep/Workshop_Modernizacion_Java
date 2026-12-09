package com.workshop.geografia.repository;

import com.workshop.geografia.domain.Distrito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DistritoRepository extends JpaRepository<Distrito, Long> {

    List<Distrito> findByCantonIdOrderByNombre(Long cantonId);
}
