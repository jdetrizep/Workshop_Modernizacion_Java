package com.workshop.geografia.legacy;

import com.workshop.geografia.domain.Canton;
import com.workshop.geografia.domain.Distrito;
import com.workshop.geografia.domain.Pais;
import com.workshop.geografia.domain.Provincia;

import java.util.Locale;

/**
 * Componente de laboratorio (Módulos 3 y 4): describe cualquier nivel geográfico.
 * Candidatos: pattern matching para instanceof, switch expressions, text blocks,
 * String.formatted, y APIs deprecadas en JDK posteriores (new Locale).
 */
public final class DescriptorGeografico {

    private static final Locale LOCALE_CR = new Locale("es", "CR");

    private DescriptorGeografico() {
    }

    public static String describir(Object entidad) {
        if (entidad instanceof Pais) {
            Pais p = (Pais) entidad;
            return "País " + p.getNombre() + " [" + p.getCodigo() + "]";
        } else if (entidad instanceof Provincia) {
            Provincia p = (Provincia) entidad;
            return "Provincia " + p.getNombre();
        } else if (entidad instanceof Canton) {
            Canton c = (Canton) entidad;
            return "Cantón " + c.getNombre();
        } else if (entidad instanceof Distrito) {
            Distrito d = (Distrito) entidad;
            return "Distrito " + d.getNombre();
        } else if (entidad == null) {
            throw new IllegalArgumentException("La entidad no puede ser nula");
        } else {
            return "Desconocido";
        }
    }

    public static int nivel(String tipo) {
        int resultado;
        switch (tipo.toUpperCase(LOCALE_CR)) {
            case "PAIS":
                resultado = 1;
                break;
            case "PROVINCIA":
                resultado = 2;
                break;
            case "CANTON":
                resultado = 3;
                break;
            case "DISTRITO":
                resultado = 4;
                break;
            default:
                throw new IllegalArgumentException("Tipo no soportado: " + tipo);
        }
        return resultado;
    }

    public static String ayudaJson(String nombre, int nivel) {
        return "{\n" +
                "  \"nombre\": \"" + nombre + "\",\n" +
                "  \"nivel\": " + nivel + "\n" +
                "}";
    }
}
