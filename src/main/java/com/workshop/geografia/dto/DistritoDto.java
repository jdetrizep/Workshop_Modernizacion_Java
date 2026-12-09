package com.workshop.geografia.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Objects;

public class DistritoDto {

    private Long id;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotNull
    private Long cantonId;

    public DistritoDto() {
    }

    public DistritoDto(Long id, String nombre, Long cantonId) {
        this.id = id;
        this.nombre = nombre;
        this.cantonId = cantonId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getCantonId() { return cantonId; }
    public void setCantonId(Long cantonId) { this.cantonId = cantonId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DistritoDto that = (DistritoDto) o;
        return Objects.equals(id, that.id) && Objects.equals(nombre, that.nombre) && Objects.equals(cantonId, that.cantonId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, cantonId);
    }

    @Override
    public String toString() {
        return "DistritoDto{id=" + id + ", nombre='" + nombre + "', cantonId=" + cantonId + "}";
    }
}
