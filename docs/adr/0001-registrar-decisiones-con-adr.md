# ADR-0001: Registrar las decisiones de arquitectura con ADR

- **Estado:** Aceptado
- **Fecha:** 2026-12-01

## Contexto

Este repositorio es una guía de estudio. El código muestra *qué* se hizo, pero no *por qué* se eligió eso y no otra cosa. Dentro de seis meses (o para quien lo lea en el portfolio) el porqué es lo más valioso.

## Decisión

Cada decisión relevante (arquitectura, librería, convención, infraestructura) se documenta en un ADR numerado dentro de `docs/adr/`, siguiendo [`0000-plantilla.md`](0000-plantilla.md). Los ADR no se borran: si una decisión cambia, se escribe uno nuevo que sustituye al anterior.

## Alternativas consideradas

- **Explicarlo solo en los PR:** se pierde al buscar en el código y depende de GitHub.
- **Un único documento de diseño:** crece sin control y no muestra la evolución en el tiempo.

## Consecuencias

- ✅ El historial de decisiones se lee como un libro.
- ✅ Obliga a pensar alternativas antes de decidir.
- ⚠️ Hay que tener disciplina para escribirlos. `CLAUDE.md` lo exige.

## Para estudiar

- Michael Nygard, *Documenting Architecture Decisions* (2011).
- https://adr.github.io/
