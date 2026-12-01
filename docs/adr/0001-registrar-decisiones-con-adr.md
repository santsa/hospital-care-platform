# ADR-0001: Registrar las decisiones de arquitectura con ADR

- **Estado:** Aceptado
- **Fecha:** 2026-12-01

## Contexto

El código muestra *qué* se hizo, pero no *por qué* se eligió esa opción frente a otras. Sin ese contexto, las decisiones se cuestionan o se revierten sin conocer sus motivos.

## Decisión

Cada decisión relevante (arquitectura, librería, convención, infraestructura) se documenta en un ADR numerado dentro de `docs/adr/`, siguiendo [`0000-plantilla.md`](0000-plantilla.md). Los ADR no se borran: si una decisión cambia, se escribe uno nuevo que sustituye al anterior.

## Alternativas consideradas

- **Explicarlo solo en los PR:** se pierde al buscar en el código y depende de GitHub.
- **Un único documento de diseño:** crece sin control y no muestra la evolución en el tiempo.

## Consecuencias

- ✅ Queda un historial trazable de decisiones.
- ✅ Obliga a pensar alternativas antes de decidir.
- ⚠️ Hay que tener disciplina para escribirlos. `CLAUDE.md` lo exige.

## Referencias

- Michael Nygard, *Documenting Architecture Decisions* (2011).
- https://adr.github.io/
