# Módulo 5 — Laboratorio de cierre (1,5 h)

Ciclo simplificado de modernización sobre un componente de laboratorio (sugerido: `legacy/ReporteGeografico`, o `CantonService` + su controlador).

1. **Analizar** el componente con Copilot (responsabilidades, dependencias, riesgos).
2. **Identificar** una oportunidad concreta de modernización.
3. **Definir** cambios y cómo validarlos (pruebas existentes + nuevas, cobertura).
4. **Ejecutar** la transformación en pasos pequeños y verificar con `mvn test`.
5. **Reflexionar**: limitaciones, riesgos y actividades pendientes para microservicios reales (pruebas de contrato, rendimiento, seguridad, observabilidad, pipeline CI/CD, despliegue gradual).

## Checklist de salida
- [ ] Compila y pasa pruebas en Java 17
- [ ] Cobertura ≥ línea base
- [ ] Contrato REST sin cambios
- [ ] Cambios revisados línea a línea
- [ ] Riesgos pendientes documentados
