# Módulo 3 — Modernización Java y Jarvis asistida por IA (3 h)

**Resultado esperado:** acelerar transformaciones técnicas con cambios incrementales y verificables.

## Ejercicios (un commit por ejercicio, `mvn test` en verde entre cada uno)
1. **Build**: `java.version` 11 → 17; actualizar `maven-compiler`/JaCoCo si hace falta. Diagnosticar errores con Copilot.
2. **DTOs → records**: `PaisDto`, `ProvinciaDto`, `CantonDto`, `DistritoDto` (ajustar getters `getX()` → `x()` en mapper, servicios y pruebas; Jackson y Bean Validation funcionan con records).
3. **Streams**: `Collectors.toList()` → `.toList()` (nota: lista inmutable).
4. **`DescriptorGeografico`**: pattern matching para `instanceof`, `switch` expression, text block en `ayudaJson`, reemplazo de `new Locale(..)` por `Locale.of` (JDK 19+) o `Locale.forLanguageTag`.
5. **`ReporteGeografico`**: `Comparator.comparing`, `List.sort`, text blocks / `formatted`.
6. **Spring Boot 3 / jakarta**: parent 2.7.x → 3.x; `javax.persistence|validation` → `jakarta.*`; revisar propiedades que cambiaron.
7. **Jarvis 1.7.15 → 2.0.0**: actualizar `jarvis.version`, resolver incompatibilidades de compilación con Copilot, revisar configuración y beans de Jarvis.

## Reglas
- Revisar cada diff generado por Copilot antes de aceptarlo.
- No mezclar migración de plataforma con refactor funcional en el mismo commit.
- Si una prueba falla, entender la causa antes de modificar la prueba.
