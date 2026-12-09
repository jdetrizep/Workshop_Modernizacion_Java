package com.workshop.geografia.repository;

import com.workshop.geografia.domain.Pais;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaisRepository extends JpaRepository<Pais, Long> {

    boolean existsByCodigo(String codigo);
}
