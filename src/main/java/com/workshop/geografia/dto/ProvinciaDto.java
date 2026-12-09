package com.workshop.geografia.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Objects;

public class ProvinciaDto {

    private Long id;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    @NotNull
    private Long paisId;

    public ProvinciaDto() {
    }

    public ProvinciaDto(Long id, String nombre, Long paisId) {
        this.id = id;
        this.nombre = nombre;
        this.paisId = paisId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Long getPaisId() { return paisId; }
    public void setPaisId(Long paisId) { this.paisId = paisId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProvinciaDto that = (ProvinciaDto) o;
        return Objects.equals(id, that.id) && Objects.equals(nombre, that.nombre) && Objects.equals(paisId, that.paisId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, paisId);
    }

    @Override
    public String toString() {
        return "ProvinciaDto{id=" + id + ", nombre='" + nombre + "', paisId=" + paisId + "}";
    }
}
