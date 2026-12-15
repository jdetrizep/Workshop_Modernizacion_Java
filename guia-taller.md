# Guía del taller: Modernización de Java con GitHub Copilot

Workshop técnico intensivo (10 horas, 80 % práctico, hasta 7 desarrolladores Java Senior) para modernizar una aplicación de **Java 11 → Java 17** y **Jarvis Framework 1.7.15 → 2.0.0** con apoyo de GitHub Copilot.

Este repositorio contiene la **aplicación de laboratorio en su estado inicial (línea base)**: una API REST de **Geografía** que registra **Países → Provincias → Cantones → Distritos**.

## Estado de la línea base

| Elemento | Versión inicial | Objetivo del workshop |
|---|---|---|
| Java | 11 | 17 |
| Jarvis Framework | 1.7.15 (`jarvis.version` en `pom.xml`) | 2.0.0 |
| Spring Boot | 2.7.18 (`javax.*`) | Lo que exija Jarvis 2.0.0 (Spring Boot 3.x → `jakarta.*`) |
| Pruebas | JUnit 5 + Mockito + JaCoCo | Sin pérdida de cobertura |

> **Jarvis es un framework simulado para este workshop.** La línea base usa `com.taller.jarvis:jarvis-sim-core:1.7.15` con Java 11; durante la migración se actualizará a 2.0.0 con Java 17. El facilitador instala ambas versiones desde la carpeta hermana `..\infraestructura-jarvis\` con `instalar-jarvis.bat`; no se requiere repositorio remoto ni credenciales. El endpoint `POST /api/paises/{id}/auditoria` demuestra su uso inicial. Ver [`docs/workshop/00-preparacion.md`](docs/workshop/00-preparacion.md).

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

- JDK 11 para la línea base y JDK 17 para la migración. Con Jarvis 1.7.15, la prueba de auditoría falla intencionalmente si se ejecuta en Java 17.
- Maven 3.8+
- GitHub Copilot (Chat + modo agente) en el IDE

## Guía paso a paso: ejecutar la aplicación en VS Code

### 1. Instalar los requisitos

| Herramienta | Versión | Verificación |
|---|---|---|
| JDK | 11 para la línea base y 17 para la migración | `java -version` |
| Maven | 3.8 o superior | `mvn -version` |
| Git | cualquiera reciente | `git --version` |
| VS Code | última estable | — |

Extensiones de VS Code (menú *Extensions*, `Ctrl+Shift+X`):

- **Extension Pack for Java** (Microsoft): incluye soporte de lenguaje, depurador, Maven y pruebas.
- **Spring Boot Extension Pack** (VMware): panel de aplicaciones Spring y soporte de `application.yml`.
- **GitHub Copilot** y **GitHub Copilot Chat**: se usan a partir del Módulo 1.

> Si tienes varios JDK instalados, apunta VS Code al JDK 11 con `java.configuration.runtimes` en *Settings* (JSON):
>
> ```json
> "java.configuration.runtimes": [
>   { "name": "JavaSE-11", "path": "C:/Java/jdk-11", "default": true }
> ]
> ```
>
> La ruta es un ejemplo: ajústala a tu instalación (en Linux/macOS, p. ej. `/usr/lib/jvm/java-11-openjdk`).

### 2. Obtener el código

```bash
git clone https://github.com/jdetrizep/Workshop_Modernizacion_Java.git
cd Workshop_Modernizacion_Java
code .
```

Al abrir la carpeta, VS Code pregunta si confías en los autores: elige **Yes, I trust the authors**. Espera a que la barra inferior termine de importar el proyecto Maven (aparece "Java: Ready").

### 3. Compilar y ejecutar las pruebas

Abre la terminal integrada (`Ctrl+ñ` o *Terminal → New Terminal*):

```bash
mvn clean test
```

Resultado esperado: `Tests run: 12, Failures: 0, Errors: 0` y `BUILD SUCCESS`. El reporte de cobertura queda en `target/site/jacoco/index.html`.

### 4. Levantar la aplicación

**Opción A: terminal (la más simple)**

```bash
mvn spring-boot:run
```

**Opción B: botón Run/Debug de VS Code**

1. Abre `src/main/java/com/workshop/geografia/GeografiaApplication.java`.
2. Pulsa **Run** o **Debug** sobre el método `main` (aparece encima del método), o presiona `F5`.
3. Para depurar, coloca un *breakpoint* (clic en el margen izquierdo) en un servicio o controlador y usa **Debug**.

**Opción C: panel Spring Boot**

En la barra lateral abre **Spring Boot Dashboard**, selecciona `geografia-api` y pulsa el botón de iniciar (▶) o depurar.

**Opción D: jar empaquetado**

```bash
mvn clean package
java -jar target/geografia-api-1.0.0.jar
```

Cuando la consola muestre `Started GeografiaApplication`, la API está disponible en `http://localhost:8080`.

### 5. Verificar que funciona

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/paises
curl http://localhost:8080/api/paises/1/provincias
curl http://localhost:8080/api/paises/1/reporte
```

Crear un país:

```bash
curl -X POST http://localhost:8080/api/paises \
     -H "Content-Type: application/json" \
     -d '{"codigo":"NIC","nombre":"Nicaragua"}'
```

En Windows PowerShell usa `curl.exe` en lugar de `curl`, o prueba con la extensión **REST Client** / **Thunder Client** de VS Code.

Base de datos H2 en memoria (se reinicia en cada arranque, con datos de Costa Rica y Panamá):
`http://localhost:8080/h2-console` → JDBC URL `jdbc:h2:mem:geografia`, usuario `sa`, contraseña vacía.

### 6. Detener la aplicación

- En la terminal: `Ctrl+C`.
- En modo Run/Debug: botón cuadrado rojo de la barra de depuración.

### 7. Problemas frecuentes

| Síntoma | Causa y solución |
|---|---|
| `Port 8080 was already in use` | Otro proceso usa el puerto. Ciérralo o ejecuta `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`. |
| `release version 11 not supported` | Maven usa un JDK menor a 11. Revisa `mvn -version` y `JAVA_HOME`. |
| VS Code no reconoce el proyecto | *Ctrl+Shift+P* → **Java: Clean Java Language Server Workspace** → Restart and delete. |
| `mvn` no se reconoce | Instala Maven y agrega su carpeta `bin` al `PATH`; reinicia VS Code. |
| Falla la descarga de dependencias | Revisa conexión o proxy corporativo (`~/.m2/settings.xml`). |

## Comandos rápidos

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
