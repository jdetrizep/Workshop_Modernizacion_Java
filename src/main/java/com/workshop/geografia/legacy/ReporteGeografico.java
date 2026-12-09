package com.workshop.geografia.legacy;

import com.workshop.geografia.domain.Canton;
import com.workshop.geografia.domain.Distrito;
import com.workshop.geografia.domain.Pais;
import com.workshop.geografia.domain.Provincia;
import com.workshop.geografia.exception.RecursoNoEncontradoException;
import com.workshop.geografia.repository.PaisRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Componente de laboratorio (Módulos 3, 4 y 5).
 *
 * Escrito deliberadamente con estilo Java 11 / pre-17 para que sea un buen candidato
 * de modernización: concatenación manual de cadenas, comparadores anónimos,
 * cadenas de instanceof con casts, switch clásico, etc.
 */
@Component
public class ReporteGeografico {

    private final PaisRepository paisRepository;

    public ReporteGeografico(PaisRepository paisRepository) {
        this.paisRepository = paisRepository;
    }

    @Transactional(readOnly = true)
    public String generar(Long paisId) {
        Pais pais = paisRepository.findById(paisId)
                .orElseThrow(() -> new RecursoNoEncontradoException("País", paisId));

        StringBuilder sb = new StringBuilder();
        sb.append("PAÍS: ").append(pais.getNombre()).append(" (").append(pais.getCodigo()).append(")\n");

        List<Provincia> provincias = new ArrayList<>(pais.getProvincias());
        Collections.sort(provincias, new Comparator<Provincia>() {
            @Override
            public int compare(Provincia a, Provincia b) {
                return a.getNombre().compareTo(b.getNombre());
            }
        });

        for (Provincia provincia : provincias) {
            sb.append("  Provincia: ").append(provincia.getNombre()).append("\n");
            for (Canton canton : provincia.getCantones()) {
                sb.append("    Cantón: ").append(canton.getNombre()).append("\n");
                for (Distrito distrito : canton.getDistritos()) {
                    sb.append("      Distrito: ").append(distrito.getNombre()).append("\n");
                }
            }
        }
        return sb.toString();
    }
}
