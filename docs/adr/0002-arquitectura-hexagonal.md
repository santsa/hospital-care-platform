# ADR-0002: Arquitectura hexagonal en cada microservicio

- **Estado:** Aceptado
- **Fecha:** 2026-12-01

## Contexto

Cada servicio mezcla reglas clínicas (triaje Manchester, criterios de ingreso) con mucha tecnología: REST, Kafka, FHIR, LLMs, seguridad y AWS. Si las reglas clínicas dependen de esa tecnología:

- Son difíciles de testear (hace falta Kafka o un LLM para probar una regla).
- Cambiar un proveedor (Claude → Ollama) obliga a tocar el núcleo.
- Un módulo nuevo no puede reutilizar las ideas sin arrastrar las dependencias.

## Decisión

Usamos **arquitectura hexagonal (puertos y adaptadores)** con tres capas por servicio:

1. `domain`: modelo y reglas en Java puro.
2. `application`: casos de uso y puertos (`port.in` / `port.out`).
3. `adapter`: implementaciones tecnológicas de los puertos.

Las dependencias apuntan siempre hacia el dominio. Se verifica con tests de ArchUnit.

## Alternativas consideradas

- **Arquitectura en capas clásica (controller → service → repository):** más simple, pero el servicio acaba dependiendo de JPA, DTOs y frameworks; el dominio se vuelve anémico.
- **Clean Architecture con más capas:** misma idea con más ceremonia; añade capas sin beneficio claro al tamaño actual del sistema.

## Consecuencias

- ✅ El dominio se prueba en milisegundos con JUnit puro, ideal para TDD.
- ✅ La IA, FHIR y Kafka son intercambiables.
- ✅ La misma plantilla sirve para cualquier módulo futuro.
- ⚠️ Más clases (puertos, mapeadores). Es el precio de la separación y lo asumimos.

## Referencias

- Alistair Cockburn, *Hexagonal Architecture* (2005).
- Tom Hombergs, *Get Your Hands Dirty on Clean Architecture*.
