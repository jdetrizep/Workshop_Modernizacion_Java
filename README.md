# API REST de Geografía

API REST para consultar y administrar una jerarquía geográfica de países, provincias, cantones y distritos. Incluye datos de ejemplo, persistencia en H2 en memoria, validación de entradas y respuestas JSON.

## Funcionalidad

- Operaciones CRUD para los cuatro recursos geográficos.
- Consulta de provincias por país, cantones por provincia y distritos por cantón.
- Generación de un reporte textual de la jerarquía de un país.
- Registro de auditoría para la consulta de un país mediante Jarvis.
- Datos de ejemplo de Costa Rica y Panamá cargados al iniciar la aplicación.
- Health check disponible mediante Spring Boot Actuator.

## Tecnologías y versiones

| Componente | Versión / configuración | Uso |
|---|---|---|
| JDK y compilador Java | Java 11 (`java.version=11`) | Compila y ejecuta la aplicación |
| Maven | 3.8 o superior | Compilación, pruebas y empaquetado |
| Spring Boot | 2.7.18 | Plataforma y gestión de versiones de dependencias |
| Jarvis simulado | `com.taller.jarvis:jarvis-sim-core:1.7.15` | Anotación de servicio, auditoría y respuesta Jarvis |
| JaCoCo Maven Plugin | 0.8.11 | Informe de cobertura de pruebas |

El `maven-compiler-plugin` no tiene una versión declarada directamente en el proyecto: se hereda de `spring-boot-starter-parent` 2.7.18 y compila para Java 11. Las versiones de Spring Framework, Spring Data JPA, Hibernate, H2, JUnit y Mockito son administradas por el parent de Spring Boot. Consulta las versiones resueltas con `mvn dependency:tree`.

### Dependencias directas

| Dependencia | Alcance | Propósito |
|---|---|---|
| `spring-boot-starter-web` | Compilación | Controladores REST y JSON |
| `spring-boot-starter-data-jpa` | Compilación | Persistencia JPA y repositorios |
| `spring-boot-starter-validation` | Compilación | Validación de DTOs |
| `spring-boot-starter-actuator` | Compilación | Health check e información de la aplicación |
| `com.h2database:h2` | Ejecución | Base de datos en memoria |
| `com.taller.jarvis:jarvis-sim-core:1.7.15` | Compilación | Integración de auditoría Jarvis |
| `spring-boot-starter-test` | Pruebas | JUnit 5, Mockito y utilidades de pruebas Spring |

## Arquitectura

Las solicitudes recorren las capas de presentación, aplicación y persistencia. Los controladores reciben y devuelven DTOs; los servicios aplican las operaciones de negocio y transacciones; los repositorios Spring Data JPA acceden a las entidades.

```mermaid
flowchart LR
    Cliente["Cliente HTTP"] --> Controladores["Controladores REST"]
    Controladores --> Validacion["Validación de DTOs"]
    Validacion --> Servicios["Servicios transaccionales"]
    Servicios --> Mapper["GeografiaMapper"]
    Servicios --> Repositorios["Repositorios Spring Data JPA"]
    Repositorios --> JPA["JPA / Hibernate"]
    JPA --> H2[("H2 en memoria")]
    Excepciones["GlobalExceptionHandler"] -. "traduce errores HTTP" .-> Controladores
    Pais["PaisController"] --> Jarvis["Jarvis: auditoría"]
```

### Modelo de datos

Cada elemento pertenece a un único elemento del nivel superior; un elemento puede tener varios hijos.

```mermaid
erDiagram
    PAIS ||--o{ PROVINCIA : contiene
    PROVINCIA ||--o{ CANTON : contiene
    CANTON ||--o{ DISTRITO : contiene
    PAIS {
        long id PK
        string codigo UK
        string nombre
    }
    PROVINCIA {
        long id PK
        string nombre
        long pais_id FK
    }
    CANTON {
        long id PK
        string nombre
        long provincia_id FK
    }
    DISTRITO {
        long id PK
        string nombre
        long canton_id FK
    }
```

## Estructura de carpetas

```text
.
├── pom.xml
├── README.md
├── guia-taller.md
├── docs/
│   └── workshop/                 Guías y material de apoyo
└── src/
    ├── main/
    │   ├── java/com/workshop/geografia/
    │   │   ├── controller/       Endpoints REST
    │   │   ├── domain/           Entidades JPA
    │   │   ├── dto/              Modelos de entrada y salida
    │   │   ├── exception/        Excepciones y manejo global HTTP
    │   │   ├── legacy/           Descriptor y reporte geográfico
    │   │   ├── mapper/           Conversión entre entidades y DTOs
    │   │   ├── repository/       Acceso a datos con Spring Data JPA
    │   │   └── service/          Reglas de negocio y transacciones
    │   └── resources/
    │       ├── application.yml   Configuración de Spring y H2
    │       └── data.sql          Datos de ejemplo
    └── test/java/com/workshop/geografia/
        ├── GeografiaIntegrationTest.java
        ├── controller/PaisControllerTest.java
        └── service/PaisServiceTest.java
```

## API

La aplicación escucha en `http://localhost:8080`.

| Recurso | Operaciones |
|---|---|
| `/api/paises` | `GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| `/api/paises/{id}/provincias` | Lista las provincias del país |
| `/api/paises/{id}/reporte` | Devuelve el reporte jerárquico como texto |
| `/api/paises/{id}/auditoria` | Registra una consulta y devuelve una respuesta Jarvis |
| `/api/provincias` | CRUD; además, `GET /{id}/cantones` |
| `/api/cantones` | CRUD; además, `GET /{id}/distritos` |
| `/api/distritos` | CRUD |

En las operaciones de creación, las respuestas tienen estado `201 Created`; al eliminar, `204 No Content`. Los DTOs de provincia, cantón y distrito reciben la referencia a su padre mediante `paisId`, `provinciaId` y `cantonId`, respectivamente.

Errores comunes:

| Estado | Significado |
|---|---|
| `400 Bad Request` | DTO inválido |
| `404 Not Found` | Recurso inexistente |
| `409 Conflict` | Violación de integridad, por ejemplo, un código de país duplicado |

El cuerpo de error contiene `status`, `error` y `mensaje`.

Ejemplo para crear un país:

```bash
curl -X POST http://localhost:8080/api/paises \
  -H "Content-Type: application/json" \
  -d '{"codigo":"NIC","nombre":"Nicaragua"}'
```

En Windows PowerShell, utiliza `curl.exe` en lugar de `curl`.

## Base de datos y configuración

- H2 se ejecuta en memoria; los datos se reinician al detener la aplicación.
- Hibernate crea y elimina el esquema al iniciar y detener (`ddl-auto: create-drop`).
- `src/main/resources/data.sql` carga los países, provincias, cantones y distritos de ejemplo al inicio.
- Consola H2: `http://localhost:8080/h2-console`.
- JDBC URL: `jdbc:h2:mem:geografia`; usuario: `sa`; contraseña vacía.
- Health check: `http://localhost:8080/actuator/health`.

Los valores de puerto, datasource, JPA, consola H2 y endpoints Actuator están en `src/main/resources/application.yml`.

## Requisitos y compilación

Se requiere JDK 11 y Maven 3.8 o superior. En el entorno del taller, los ejecutables se encuentran bajo `%LOCALAPPDATA%\WorkshopJava`. Configura el JDK solo en la terminal actual de PowerShell:

```powershell
$tools = Join-Path $env:LOCALAPPDATA 'WorkshopJava'
$env:JAVA_HOME = Join-Path $tools 'jdk-11'
$env:Path = "$env:JAVA_HOME\bin;$tools\maven\bin;$env:Path"
mvn -version
```

Confirma que `mvn -version` indique Java 11. Desde la raíz del proyecto:

```powershell
mvn clean test
mvn spring-boot:run
```

Para empaquetar un JAR ejecutable:

```powershell
mvn clean package
java -jar target/geografia-api-1.0.0.jar
```

El plugin de Spring Boot crea `target/geografia-api-1.0.0.jar`. JaCoCo genera el informe HTML en `target/site/jacoco/index.html` durante las pruebas.

### Dependencia Jarvis local

`jarvis-sim-core:1.7.15` debe estar instalado en el repositorio Maven local. Si Maven informa que no encuentra esa dependencia, instala el framework simulado desde la carpeta hermana `infraestructura-jarvis`, proporcionada por el facilitador:

```powershell
$tools = Join-Path $env:LOCALAPPDATA 'WorkshopJava'
$env:JAVA_HOME = Join-Path $tools 'jdk-11'
$env:JAVA17_HOME = Join-Path $tools 'jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$tools\maven\bin;$env:Path"
& ..\infraestructura-jarvis\instalar-jarvis.bat
```

## Pruebas

`mvn clean test` ejecuta las 12 pruebas del proyecto:

| Clase | Tipo | Cobertura principal |
|---|---|---|
| `PaisServiceTest` | Unitaria | Conversión a DTO, normalización del código, recurso inexistente y eliminación |
| `PaisControllerTest` | Web MVC | Respuestas HTTP, validación, recurso inexistente y auditoría |
| `GeografiaIntegrationTest` | Integración | Datos semilla, reporte jerárquico y conflicto por código duplicado |

El informe de cobertura se genera con JaCoCo en `target/site/jacoco/index.html`.
