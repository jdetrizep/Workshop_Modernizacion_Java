package com.workshop.geografia.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Objects;

public class PaisDto {

    private Long id;

    @NotBlank
    @Size(min = 3, max = 3, message = "El código debe tener 3 letras (ISO alpha-3)")
    private String codigo;

    @NotBlank
    @Size(max = 100)
    private String nombre;

    public PaisDto() {
    }

    public PaisDto(Long id, String codigo, String nombre) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaisDto that = (PaisDto) o;
        return Objects.equals(id, that.id) && Objects.equals(codigo, that.codigo) && Objects.equals(nombre, that.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, codigo, nombre);
    }

    @Override
    public String toString() {
        return "PaisDto{id=" + id + ", codigo='" + codigo + "', nombre='" + nombre + "'}";
    }
}
