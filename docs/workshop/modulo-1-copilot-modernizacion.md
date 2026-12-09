# Módulo 1 — GitHub Copilot para modernización empresarial (1,5 h)

**Resultado esperado:** los participantes saben usar Copilot para analizar y trabajar con código existente.

## Laboratorio: exploración guiada del repositorio
Usar Copilot Chat (con el repo como contexto, `#codebase`) para:

1. Explicar la arquitectura en capas y el flujo de `POST /api/provincias`.
2. Listar responsabilidades de `PaisService`, `GeografiaMapper` y `GlobalExceptionHandler`.
3. Explicar `legacy/ReporteGeografico` y `legacy/DescriptorGeografico` a un desarrollador junior.
4. Pedir sugerencias de mejora (y evaluarlas críticamente).

## Prompts sugeridos
- "Explica el modelo País → Provincia → Cantón → Distrito y cómo se persiste."
- "¿Qué clases participan al crear un cantón? Muestra el flujo en pasos."
- "Identifica code smells en `legacy/` sin modificar el código."

## Ingeniería de contexto
Practicar: adjuntar archivos específicos, usar `#file`, `#codebase`, definir un archivo `.github/copilot-instructions.md` con convenciones del proyecto, y comparar respuestas con y sin contexto.
