package com.workshop.geografia.mapper;

import com.workshop.geografia.domain.*;
import com.workshop.geografia.dto.*;
import org.springframework.stereotype.Component;

@Component
public class GeografiaMapper {

    public PaisDto toDto(Pais p) {
        return new PaisDto(p.getId(), p.getCodigo(), p.getNombre());
    }

    public ProvinciaDto toDto(Provincia p) {
        return new ProvinciaDto(p.getId(), p.getNombre(), p.getPais().getId());
    }

    public CantonDto toDto(Canton c) {
        return new CantonDto(c.getId(), c.getNombre(), c.getProvincia().getId());
    }

    public DistritoDto toDto(Distrito d) {
        return new DistritoDto(d.getId(), d.getNombre(), d.getCanton().getId());
    }
}
