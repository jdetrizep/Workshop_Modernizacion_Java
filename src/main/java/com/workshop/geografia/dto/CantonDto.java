package com.workshop.geografia.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Objects;

public class CantonDto {

    private Long id;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotNull
    private Long provinciaId;

    public CantonDto() {
    }

    public CantonDto(Long id, String nombre, Long provinciaId) {
        this.id = id;
        this.nombre = nombre;
        this.provinciaId = provinciaId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getProvinciaId() { return provinciaId; }
    public void setProvinciaId(Long provinciaId) { this.provinciaId = provinciaId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CantonDto that = (CantonDto) o;
        return Objects.equals(id, that.id) && Objects.equals(nombre, that.nombre) && Objects.equals(provinciaId, that.provinciaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, provinciaId);
    }

    @Override
    public String toString() {
        return "CantonDto{id=" + id + ", nombre='" + nombre + "', provinciaId=" + provinciaId + "}";
    }
}
