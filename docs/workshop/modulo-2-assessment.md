# Módulo 2 — Assessment y planificación (2 h)

**Resultado esperado:** identificar cómo la IA apoya el assessment sin sustituir la evaluación técnica.

## Laboratorio
Con Copilot, producir un informe de assessment que cubra:

1. **Dependencias Maven**: `mvn dependency:tree`; versión de Spring Boot, Hibernate, H2, JaCoCo, Jarvis.
2. **Compatibilidad Java 11 → 17**: APIs removidas/encapsuladas (acceso reflexivo `--illegal-access`, JAXB/Java EE no incluidos en JDK), plugins que requieren versión mínima, bytecode de JaCoCo.
3. **Spring**: Spring Boot 2.7 → 3.x implica Spring 6, Java 17 mínimo y migración `javax.*` → `jakarta.*`.
4. **Jarvis Framework**: riesgos de la 1.7.15 → 2.0.0 (revisar notas de release de la versión mayor; cambios de API, configuración y dependencias transitivas).
5. Línea base de pruebas: `mvn test` y cobertura JaCoCo actuales.

## Spec-Driven Development (SDD)
Redactar una especificación breve (`docs/workshop/spec-migracion.md`) con: alcance, cambios por etapa, criterios de aceptación (compila en 17, 11 pruebas en verde, cobertura ≥ línea base, API sin cambios de contrato) y plan de reversión. Pedir a Copilot que la revise y proponga actividades y criterios de validación.

## Entregable
Tabla de riesgos priorizada + plan en etapas incrementales.
