# Preparación del facilitador

## 1. Instalar Jarvis simulado
Jarvis es un framework simulado que permite practicar una migración sin depender de un repositorio corporativo. Desde la raíz de `Workshop_Modernizacion_Java`, instala las versiones 1.7.15 y 2.0.0 en el repositorio Maven local:

```powershell
$tools = Join-Path $env:LOCALAPPDATA 'WorkshopJava'
$env:JAVA_HOME = Join-Path $tools 'jdk-11'
$env:JAVA17_HOME = Join-Path $tools 'jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$tools\maven\bin;$env:Path"
& ..\infraestructura-jarvis\instalar-jarvis.bat
```

El instalador necesita ambos JDK: usa Java 11 para compilar Jarvis 1.7.15 y Java 17 para compilar Jarvis 2.0.0. La dependencia `com.taller.jarvis:jarvis-sim-core:${jarvis.version}` ya está activa en el `pom.xml`; no agregues repositorios remotos ni credenciales.

La línea base del workshop usa Java 11 y Jarvis 1.7.15. El endpoint `POST /api/paises/{id}/auditoria` de `PaisController` muestra la anotación `@JarvisService`, la auditoría y la respuesta `JarvisResponse`.

## 2. Verificar la línea base
```bash
java -version      # 11 para la línea base; usa 17 cuando migres Jarvis a 2.0.0
mvn clean test     # 12 pruebas en verde
```

## 3. Entorno del participante
- IDE con GitHub Copilot Chat y modo agente habilitado.
- JDK 11 **y** JDK 17 instalados en `%LOCALAPPDATA%\WorkshopJava`.
- Jarvis simulado 1.7.15 y 2.0.0 instalados localmente siguiendo el paso 1.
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
