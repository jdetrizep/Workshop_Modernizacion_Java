# Workshop: Modernización Java con GitHub Copilot

Workshop técnico intensivo (10 horas, 80 % práctico, hasta 7 desarrolladores Java Senior) para modernizar una aplicación de **Java 11 → Java 17** y **Jarvis Framework 1.7.15 → 2.0.0** con apoyo de GitHub Copilot.

Este repositorio contiene la **aplicación de laboratorio en su estado inicial (línea base)**: una API REST de **Geografía** que registra **Países → Provincias → Cantones → Distritos**.

## Estado de la línea base

| Elemento | Versión inicial | Objetivo del workshop |
|---|---|---|
| Java | 11 | 17 |
| Jarvis Framework | 1.7.15 (`jarvis.version` en `pom.xml`) | 2.0.0 |
| Spring Boot | 2.7.18 (`javax.*`) | Lo que exija Jarvis 2.0.0 (Spring Boot 3.x → `jakarta.*`) |
| Pruebas | JUnit 5 + Mockito + JaCoCo | Sin pérdida de cobertura |

> **Jarvis Framework no es público en Maven Central.** El `pom.xml` incluye el bloque de dependencia comentado y la propiedad `jarvis.version`. Antes del taller, el facilitador debe reemplazar `groupId`/`artifactId`, configurar el repositorio privado y las credenciales en `~/.m2/settings.xml` (nunca en el repo) y descomentar la dependencia. Ver [`docs/workshop/00-preparacion.md`](docs/workshop/00-preparacion.md).

## Modelo de dominio

```
Pais (codigo ISO-3, nombre)
 └── Provincia (nombre)
      └── Canton (nombre)
           └── Distrito (nombre)
```

## API REST

| Recurso | Endpoints |
|---|---|
| `/api/paises` | `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`, `GET /{id}/provincias`, `GET /{id}/reporte` |
| `/api/provincias` | CRUD + `GET /{id}/cantones` |
| `/api/cantones` | CRUD + `GET /{id}/distritos` |
| `/api/distritos` | CRUD |

Provincias, cantones y distritos reciben el id del padre en el cuerpo (`paisId`, `provinciaId`, `cantonId`). Errores: `400` validación, `404` no encontrado, `409` violación de integridad (p. ej. código de país duplicado).

Ejemplo:

```bash
curl -X POST localhost:8080/api/paises -H 'Content-Type: application/json' \
     -d '{"codigo":"NIC","nombre":"Nicaragua"}'
curl localhost:8080/api/paises/1/reporte
```

Datos semilla (Costa Rica y Panamá) se cargan desde `src/main/resources/data.sql` en una base **H2 en memoria**. Consola H2: `http://localhost:8080/h2-console` (JDBC `jdbc:h2:mem:geografia`, usuario `sa`, sin clave).

## Requisitos

- JDK 11 (para la línea base; también compila con JDK 17/21 usando `--release 11`)
- Maven 3.8+
- GitHub Copilot (Chat + modo agente) en el IDE

## Comandos

```bash
mvn test                 # pruebas + reporte JaCoCo en target/site/jacoco/index.html
mvn spring-boot:run      # levanta la API en :8080
mvn package              # genera target/geografia-api-1.0.0.jar
```

## Estructura

```
src/main/java/com/workshop/geografia/
├── controller/   REST (4 recursos)
├── service/      Lógica de negocio y transacciones
├── repository/   Spring Data JPA
├── domain/       Entidades JPA (javax.persistence)
├── dto/          DTOs clásicos con getters/setters/equals/hashCode
├── mapper/       Entidad → DTO
├── exception/    Manejo global de errores
└── legacy/       Componentes de laboratorio con estilo pre-Java 17
src/test/java/    Pruebas unitarias (Mockito), de capa web y de caracterización
docs/workshop/    Guías por módulo
```

## Programa del workshop

| # | Módulo | Duración | Guía |
|---|---|---|---|
| 1 | GitHub Copilot para modernización empresarial | 1,5 h | [módulo 1](docs/workshop/modulo-1-copilot-modernizacion.md) |
| 2 | Assessment y planificación con IA | 2 h | [módulo 2](docs/workshop/modulo-2-assessment.md) |
| 3 | Modernización Java y Jarvis asistida por IA | 3 h | [módulo 3](docs/workshop/modulo-3-modernizacion.md) |
| 4 | Pruebas y validación asistidas por IA | 2 h | [módulo 4](docs/workshop/modulo-4-pruebas.md) |
| 5 | Laboratorio de cierre | 1,5 h | [módulo 5](docs/workshop/modulo-5-cierre.md) |

Recomendación: cada participante trabaja en su propia rama (`git checkout -b participante/<nombre>`) y se hace un commit por cada cambio verificable.

## Autoría

- **Autor y mantenedor:** [@jdetrizep](https://github.com/jdetrizep)
- **Asistente de desarrollo:** Claude (Anthropic), como apoyo en la generación y documentación del proyecto, bajo la dirección y revisión del autor.

## Licencia

[MIT](LICENSE)
