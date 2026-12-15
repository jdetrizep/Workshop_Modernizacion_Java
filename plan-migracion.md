# Plan de migración guiada: Java 11 → 17 y Jarvis 1.7.15 → 2.0.0

Este laboratorio de 10 horas enseña a **analizar, decidir, migrar y verificar con GitHub Copilot**. El objetivo es que la API de Geografía conserve su contrato. El plan no aplica la migración: cada participante la realiza por etapas en su propia rama y explica qué verificó. Consulta la [guía del taller](../../guia-taller.md) para preparar VS Code y el [material del facilitador](00-preparacion.md) para instalar Jarvis.

En VS Code, usa **Ask** para explorar sin editar y **Plan**, si está disponible, para contrastar la secuencia y los riesgos. Pasa a **Agent** solo para una tarea aprobada: adjunta los archivos relevantes, indica qué queda fuera del alcance y exige que muestre el diff y los comandos que ejecutó. Antes de aceptar cambios, revisa tú mismo el resultado y las pruebas.

| Etapa | Material | Tiempo | Entregable |
|---|---|---:|---|
| 1. Preparar y caracterizar | [Módulo 1](modulo-1-copilot-modernizacion.md) | 1,5 h | Línea base reproducible y mapa de código |
| 2. Validar y planificar | [Módulo 2](modulo-2-assessment.md) | 2 h | Especificación, riesgos y decisiones con evidencia |
| 3. Migrar en pasos parciales | [Módulo 3](modulo-3-modernizacion.md) | 3 h | Diagnósticos reproducidos y commits verdes |
| 4. Revisar pruebas y modernizar | [Módulo 4](modulo-4-pruebas.md) | 2 h | Pruebas reforzadas y comparación JaCoCo |
| 5. Validar y cerrar | [Módulo 5](modulo-5-cierre.md) | 1,5 h | Evidencia final y ejercicio autónomo |

## 1. Preparar y caracterizar la línea base

1. Verificar el estado con `git status --short`, anotar `git rev-parse --short HEAD` y crear una rama propia desde esa referencia. Conservarla como punto de comparación y reversión.
2. Confirmar que VS Code y Maven usan Java 11 para el proyecto. El JDK del servidor de lenguaje de VS Code y el de Maven son configuraciones distintas. En PowerShell, sin cambiar variables globales:

   ```powershell
   $tools = Join-Path $env:LOCALAPPDATA 'WorkshopJava'
   $env:JAVA_HOME = Join-Path $tools 'jdk-11'
   $env:Path = "$env:JAVA_HOME\bin;$tools\maven\bin;$env:Path"
   mvn -version
   mvn -B clean test
   ```

3. Confirmar que están disponibles ambas versiones de Jarvis en el repositorio Maven local. Si falta alguna, seguir [la instalación del facilitador](00-preparacion.md#1-instalar-jarvis-simulado). No agregar repositorios remotos.
4. Guardar, fuera de `target` y del repositorio, los resultados y el `jacoco.xml` de cada punto de control: `clean` borra `target`. La medición de referencia con Maven 3.9.12 y Java 11 fue **12 pruebas, 0 fallos, 0 errores, 0 omitidas**; **135/307 líneas** (43,97 %) y **6/69 ramas** (8,70 %). Un mensaje de H2 por código duplicado es esperado en la prueba de conflicto.
5. Capturar ejemplos HTTP de la línea base con REST Client o `curl.exe`, según la [matriz final](#5-validar-y-cerrar). En modo de solo lectura, pedir a Copilot que trace `POST /api/provincias`: entrada y validación del DTO, búsqueda del país, guardado y mapeo. Abrir los archivos que cite y comprobar el recorrido.

## 2. Validar el diagnóstico y tomar decisiones

### Inventario verificado

| Evidencia en el proyecto | Riesgo o decisión |
|---|---|
| [POM](../../pom.xml): Java 11, Boot 2.7.18, Jarvis 1.7.15 y JaCoCo 0.8.11. El compilador se hereda del parent. | Medir antes de cambiar plugins. No subir el parent, JaCoCo ni dependencias por arrastre. |
| [PaisController](../../src/main/java/com/workshop/geografia/controller/PaisController.java): extiende `JarvisAuditLogger`, usa `@JarvisService(modulo = "GEOGRAFIA")` y llama a `registrarEventoLegacy` únicamente en la auditoría. | Jarvis 1 usa reflexión sobre `String.value`; con Java 17 falla en ejecución aunque compile. Jarvis 2, según sus fuentes y POM locales, se compila para Java 17, ofrece `registrarAuditoria(String nivel, String evento)`, conserva `@JarvisService` y devuelve un `record` con `codigo` y `mensaje`. No declara dependencias de Spring. |
| [Entidades](../../src/main/java/com/workshop/geografia/domain), [DTOs](../../src/main/java/com/workshop/geografia/dto) y [controladores](../../src/main/java/com/workshop/geografia/controller): usan `javax.persistence` y `javax.validation`, incluido `@Valid`. | Migrar a `jakarta.*` solo si se adopta Boot 3. No reemplazar todos los `javax.*` ni agregar APIs antiguas para hacer compilar una pila nueva. |
| [Configuración](../../src/main/resources/application.yml) y [datos semilla](../../src/main/resources/data.sql): H2 en memoria, esquema `create-drop` e inicialización SQL después de JPA. | Si cambia la plataforma, verificar arranque, relaciones y datos semilla antes de tocar SQL o propiedades. |
| [Manejador de errores](../../src/main/java/com/workshop/geografia/exception/GlobalExceptionHandler.java) y [reporte](../../src/main/java/com/workshop/geografia/legacy/ReporteGeografico.java). | Preservar `status`, `error` y `mensaje` en 400/404/409; conservar texto UTF-8, niveles y orden de provincias en el reporte. No introducir `ProblemDetail` como efecto colateral. |

En una especificación breve de trabajo, registrar cada decisión con evidencia, alternativa, riesgo, prueba que la valida y condición para revertir. Antes de aprobarla:

1. Ejecutar `mvn dependency:tree` y `mvn help:effective-pom` en Java 11. Registrar la versión resuelta de Jarvis, Hibernate, H2 y Jackson, y los plugins efectivos de compilación, pruebas y cobertura. Revisar los POM y las firmas de los dos JAR locales (por ejemplo, con `javap` y `-classpath`). No confiar en supuestas notas de una biblioteca pública: Jarvis aquí es simulado.
2. **Aprobar Java 17 + Jarvis 2 como objetivo obligatorio.** Mantener Boot 2.7.18 en el primer punto verde para aislar el cambio. La ausencia de una dependencia Spring en Jarvis 2 no sustituye la verificación del contexto y la respuesta JSON real.
3. **Decidir si Boot 3 entra en el alcance.** Si el objetivo del grupo incluye Jakarta, elegir y justificar una versión concreta de Boot 3 compatible con Java 17 y reservar una tarea y un commit propios. Si no, registrar el motivo y dejarlo pendiente. La línea 2.7 se usa aquí como escalón didáctico, no como recomendación de plataforma de producción.
4. **Diferir los refactors opcionales.** Seleccionar uno para practicar, con una prueba de caracterización previa. No adoptar `record`, `Stream.toList()` o una nueva forma de errores como parte automática del cambio de JDK.
5. Aprobar la matriz de pruebas y nombrar el último commit verde desde el cual retomar cada ejercicio. La especificación define el objetivo y las validaciones, pero **deja pendiente implementar el cambio de auditoría Jarvis** hasta que el participante observe y explique los fallos.

**Prompt de análisis:** «En modo de solo lectura, compara el POM, el controlador, las pruebas y las firmas locales de Jarvis. Separa hechos de hipótesis. Haz una tabla de riesgos con archivo, síntoma esperado, comprobación y decisión. ¿Qué no puedes concluir sin ejecutar una prueba? No edites nada».

## 3. Migrar en pasos parciales y practicar el diagnóstico

Para cada demostración: **predecir → ejecutar → capturar el primer error relevante → revisar la evidencia con Copilot → aplicar el cambio mínimo → volver a probar**. Registrar comando, JDK, causa, corrección y resultado. Los fallos son temporales: no se incorporan al historial entregable.

### 3.1 Java 17 con Jarvis 1: falla en ejecución

En una terminal de laboratorio, mantener intacto el POM y cambiar solo la configuración efectiva:

```powershell
$tools = Join-Path $env:LOCALAPPDATA 'WorkshopJava'
$env:JAVA_HOME = Join-Path $tools 'jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$tools\maven\bin;$env:Path"
mvn -version
mvn -B clean test '-Djava.version=17' '-Dtest=PaisControllerTest#auditarPaisRetornaRespuestaJarvis'
```

Resultado reproducido: Maven usa Java 17, el código compila y la prueba de auditoría falla con `InaccessibleObjectException`, causada por el acceso reflectivo a `String.value` en Jarvis 1. Distinguir este error de un `invalid target release: 17` o `release version 17 not supported`, que indica un JDK incorrecto para compilar a 17. Resolver este último verificando `mvn -version`; **no** abrir módulos con `--add-opens` ni saltar pruebas para ocultar el fallo de Jarvis.

### 3.2 Jarvis 2 sin adaptar el código: falla de compilación

Con Maven confirmado en Java 17, ejecutar:

```powershell
mvn -B clean compile '-Djava.version=17' '-Djarvis.version=2.0.0'
```

Resultado reproducido: `cannot find symbol` al llamar a `registrarEventoLegacy`. Si en vez de eso aparece `Could not find artifact`, comprobar el repositorio Maven local e instalar con la [guía del facilitador](00-preparacion.md). Si aparece `class file has wrong version 61.0, should be 55.0`, comprobar que Maven no esté usando Java 11 para leer clases de Java 17. Resolver primero el entorno y repetir solamente el paso afectado.

**Pausa para el participante:** adjuntar a Copilot el primer error, el controlador, la prueba y las firmas locales verificadas. Pedirle que proponga **solo** cómo adaptar la auditoría, que justifique el nivel elegido (por ejemplo, `INFO` para un evento normal) y que identifique qué salida HTTP no debe cambiar. Antes de aceptar, comprobar la firma nueva y si la excepción declarada sigue siendo necesaria. No cambiar el test de `codigo` y `mensaje` para acomodar una regresión.

### 3.3 Integrar el primer cambio verde

Aplicar en el POM las versiones Java 17 y Jarvis 2.0.0 y adaptar la llamada del controlador manteniendo el módulo, el evento y el contrato HTTP. No añadir configuración ni beans sin evidencia de que se necesitan. Seleccionar Java 17 también como JDK del proyecto en VS Code.

1. Ejecutar la prueba de auditoría sin sobrescribir versiones por CLI: `mvn -B test '-Dtest=PaisControllerTest#auditarPaisRetornaRespuestaJarvis'`.
2. Ejecutar `mvn -B clean test` y comprobar que las 12 pruebas originales siguen verdes; revisar el árbol para confirmar Jarvis 2 y probar `POST /api/paises/1/auditoria` con la aplicación en ejecución.
3. Revisar `git diff` y `git diff --check`; crear **un commit verde** de Java + Jarvis. Aunque hubo dos tareas de diagnóstico, separar esos cambios en commits rompería un punto de control. Registrar los dos fallos y sus resoluciones en la evidencia, no en commits que no pasen pruebas.

### 3.4 Spring Boot 3 / Jakarta: solo si se aprobó

En un cambio temporal, actualizar únicamente el parent a la versión acordada y compilar. Pedir a Copilot que clasifique los errores: los paquetes `javax.persistence` y `javax.validation` que ya no están disponibles en la pila nueva deben migrarse en entidades, anotaciones de DTOs y `@Valid` de los controladores. No sustituir imports de forma global.

Después del ajuste, volver a resolver dependencias y ejecutar la suite. Si falla el arranque, identificar la causa anidada del primer fallo y distinguir un error de mapeo JPA de uno de carga de `data.sql`. Validar también las restricciones, los campos de errores, el reporte y el endpoint Jarvis antes de hacer un commit separado. No editar SQL, propiedades ni tests preventivamente para silenciar un error no observado.

## 4. Revisar pruebas y modernizar con protección

Priorización de pruebas: caracterizar primero el código que se vaya a cambiar. Agregar pruebas que deban funcionar con Java 11 antes del cambio correspondiente si existe una brecha de contrato; volver a ejecutarlas con Java 17. Ajustar pruebas existentes solo por cambios internos justificados, no por una salida HTTP inesperada.

| Pruebas existentes o brecha | Acción y señal de calidad |
|---|---|
| [PaisControllerTest](../../src/test/java/com/workshop/geografia/controller/PaisControllerTest.java): 5 pruebas MVC; valida la anotación y el JSON de auditoría con el logger real, pero no el texto que emite. | Conservar `200`, `codigo`, `mensaje` y módulo. Si se altera la auditoría, agregar un caso de integración con un país semilla que compruebe el evento y el nivel por un mecanismo de captura de salida, sin sustituir el logger. |
| [PaisServiceTest](../../src/test/java/com/workshop/geografia/service/PaisServiceTest.java): 4 pruebas unitarias de DTOs, normalización, inexistencia y borrado. | Mantenerlas. Si se toca la validación del padre o el listado de cantones, agregar casos focalizados: creación válida, padre inexistente y filtrado por provincia. |
| [GeografiaIntegrationTest](../../src/test/java/com/workshop/geografia/GeografiaIntegrationTest.java): 3 casos de datos semilla, reporte y código duplicado. | Si cambia el reporte, fijar orden de provincias y formato (acentos e indentación). Si cambia Boot o la validación, agregar un POST inválido a un recurso hijo y verificar `400` y el campo en `mensaje`. |
| [DescriptorGeografico](../../src/main/java/com/workshop/geografia/legacy/DescriptorGeografico.java): sin prueba dedicada. | Si se elige, cubrir los cuatro tipos, entidad nula o desconocida y tipo inválido en `nivel`; conservar el formato de `ayudaJson` si se toca. El argumento `nivel` de `ayudaJson` no se valida actualmente: no inventar una excepción como parte del refactor. |

Refactors optativos, en commits separados: convertir primero un DTO a `record` (revisar accesores, mutaciones, validación y JSON); sustituir `Collectors.toList()` solo tras comprobar que los consumidores no modifican la lista; o modernizar `DescriptorGeografico` con pattern matching para `instanceof`, `switch` expression y `Locale.forLanguageTag("es-CR")`. `Locale.of` no está disponible en Java 17. En el reporte, conservar la copia de la colección JPA antes de ordenarla; no ordenar más niveles que antes.

**Prompt de pruebas:** «Revisa estas pruebas y el diff. Identifica una regresión real que hoy no detectarían. Propón el caso mínimo, con entradas y aserciones observables. No reescribas las expectativas existentes ni hagas mocks de lo que se quiere probar». Revisar el caso y, si conviene, provocar localmente el defecto que debe detectar y luego restaurar ese cambio temporal.

## 5. Validar y cerrar

1. En Java 17, ejecutar `mvn -B clean verify`. Exigir las 12 pruebas originales y las nuevas aprobadas sin fallos, errores ni omisiones. Comparar JaCoCo antes y después globalmente y por componentes tocados: no aceptar pérdida de cobertura sin investigar; si `record` cambia el denominador, documentar la comparación sobre comportamientos equivalentes en lugar de sumar pruebas triviales.
2. Ejecutar el JAR empaquetado con Java 17 y repetir esta matriz de la línea base en VS Code. Usar una instancia nueva de la base en memoria para que las operaciones de creación no alteren comparaciones posteriores.

   | Solicitud | Verificación |
   |---|---|
   | `GET /actuator/health` | `200`, `status: UP` |
   | `GET /api/paises` y `GET /api/paises/1/provincias` | Datos semilla, campos JSON y 7 provincias del país 1 |
   | `GET /api/paises/1/reporte` | `200`, texto UTF-8 con todos los niveles y el orden observado |
   | `POST /api/paises/1/auditoria` | `200`, `codigo: OK`, `mensaje: Auditoria registrada para Costa Rica` y evento en la salida de la aplicación |
   | `POST /api/paises` con código `X` y nombre vacío; luego con código `CRI` y nombre válido | `400` y `409`, respectivamente; verificar `status`, `error` y `mensaje` |
   | `GET /api/paises/999999` | `404` con el mismo formato de error |
   | Crear un país nuevo con código `NIC` y eliminarlo usando el id devuelto | `201` en el alta, `204` al borrar y `404` al consultar el recurso eliminado |

3. Pedir una revisión de Copilot **sin edición**: «Compara el diff con la especificación. Señala regresiones comprobables, cambios fuera de alcance y criterios sin evidencia. Cita archivos y pruebas; no des por ejecutado lo que solo inferiste». Una persona valida el diff, el alcance de cada commit y la posibilidad de revertir al punto anterior en la rama de laboratorio.
4. En el ejercicio autónomo, repetir el ciclo completo en el reporte o en un servicio hijo que no se haya refactorizado. Entregar la especificación, los errores reproducidos y resueltos, los resultados de tests/cobertura/HTTP, los commits y las decisiones pendientes. No aprobar el cierre si la auditoría o el contrato fallan aunque la compilación pase.
