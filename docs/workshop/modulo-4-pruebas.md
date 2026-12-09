# Módulo 4 — Pruebas y validación asistidas por IA (2 h)

**Resultado esperado:** integrar Copilot en QA y validación de cambios.

## Línea base existente
- `PaisServiceTest` (Mockito), `PaisControllerTest` (`@WebMvcTest`), `GeografiaIntegrationTest` (caracterización de punta a punta).
- Reporte JaCoCo: `mvn test` → `target/site/jacoco/index.html`.

## Brechas intencionales (para el laboratorio)
Sin pruebas: `ProvinciaService`, `CantonService`, `DistritoService`, `DescriptorGeografico`, `ReporteGeografico` (unitario) y los controladores de provincia/cantón/distrito.

## Laboratorio
1. Con Copilot, explicar `PaisServiceTest` y detectar escenarios faltantes.
2. Generar pruebas para el componente refactorizado en el Módulo 3 (p. ej. `DescriptorGeografico`: cada tipo, `null`, tipo desconocido, `nivel` inválido).
3. Generar `CantonServiceTest` con Mockito: provincia inexistente, creación válida, listado por provincia.
4. Ejecutar, analizar cobertura con JaCoCo y cerrar brechas.
5. **Revisión humana**: eliminar pruebas redundantes, verificar que las aserciones validan comportamiento real (no solo ausencia de excepción) y que los mocks no ocultan defectos.
