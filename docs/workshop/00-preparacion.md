# Preparación del facilitador

## 1. Integrar Jarvis Framework 1.7.15
Jarvis es un framework corporativo (no está en Maven Central). En `pom.xml`:

1. Agregar el `<repository>` privado correspondiente.
2. Guardar credenciales en `~/.m2/settings.xml` (id del servidor = id del repo). **No** commitearlas.
3. Reemplazar `REEMPLAZAR.GROUP.ID` / `REEMPLAZAR-jarvis-starter` y descomentar la dependencia.
4. Agregar el código que ejercite Jarvis (configuración, anotaciones, clientes, etc.) en los puntos donde el equipo lo use realmente: así el assessment del Módulo 2 y las incompatibilidades del Módulo 3 serán reales. Mantener `mvn test` en verde.
5. Documentar en `docs/workshop/jarvis-cambios-2.0.0.md` los cambios de ruptura de la 2.0.0 (notas de release oficiales) para el facilitador.

## 2. Verificar la línea base
```bash
java -version      # 11 (o superior compilando con --release 11)
mvn clean test     # 11 pruebas en verde
```

## 3. Entorno del participante
- IDE con GitHub Copilot Chat y modo agente habilitado.
- JDK 11 **y** JDK 17 instalados (toolchains o SDKMAN).
- Acceso al repositorio Maven privado de Jarvis.
- Rama propia por participante.

## 4. Puntos de modernización ya sembrados en el código
| Ubicación | Candidato |
|---|---|
| `dto/*Dto` | Reemplazo por `record` (equals/hashCode/toString/getters) |
| `service/*` | `Collectors.toList()` → `Stream.toList()` |
| `dto/*Dto.equals` | `getClass() != o.getClass()` → pattern matching |
| `legacy/DescriptorGeografico` | `instanceof` + cast, `switch` clásico, concatenación, `new Locale(..)` |
| `legacy/ReporteGeografico` | Clase anónima `Comparator`, `Collections.sort`, concatenación de cadenas |
| `exception/GlobalExceptionHandler` | `StringBuilder` + `Map` mutable, candidato a `record`/`ProblemDetail` |
| `domain/*`, `dto/*` | `javax.persistence` / `javax.validation` → `jakarta.*` |
| `pom.xml` | `java.version`, Spring Boot parent, JaCoCo, dependencias Jarvis |
