package com.workshop.geografia.repository;

import com.workshop.geografia.domain.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProvinciaRepository extends JpaRepository<Provincia, Long> {

    List<Provincia> findByPaisIdOrderByNombre(Long paisId);
}
