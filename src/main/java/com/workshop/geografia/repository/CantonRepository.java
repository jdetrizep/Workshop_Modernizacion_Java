package com.workshop.geografia.repository;

import com.workshop.geografia.domain.Canton;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CantonRepository extends JpaRepository<Canton, Long> {

    List<Canton> findByProvinciaIdOrderByNombre(Long provinciaId);
}
