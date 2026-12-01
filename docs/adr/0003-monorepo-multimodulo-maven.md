# ADR-0003: Monorepo multimódulo con Maven, organizado por módulos clínicos

- **Estado:** Aceptado
- **Fecha:** 2026-12-01

## Contexto

Queremos varios microservicios (llegada, triaje, consulta) y, en el futuro, módulos clínicos completos (hospitalización, obstetricia, atención primaria). Interesa versionar, compilar y probar toda la plataforma de forma coherente.

## Decisión

- Un **único repositorio** con un `pom.xml` padre.
- Primer nivel: **un directorio por módulo clínico** (`emergency/`, más adelante `inpatient/`…) más `shared-kernel/`.
- Segundo nivel: un módulo Maven por microservicio (`emergency/arrival-service`…).
- **Maven** con Maven Wrapper (`./mvnw`).
- `shared-kernel` contiene lo mínimo imprescindible (identificadores, tipos de evento base). Nada de lógica clínica.
- Los módulos clínicos se comunican solo por eventos Kafka, nunca importando código entre ellos.

## Alternativas consideradas

- **Un repositorio por microservicio:** aporta despliegue independiente, pero duplica configuración y complica los cambios transversales en esta fase.
- **Gradle:** igual de válido; Maven es más habitual en el ecosistema Spring/sanitario y su modelo declarativo es más predecible.
- **Organizar por capa técnica (`services/`, `libs/`):** oculta los bounded contexts, que es justo lo que queremos que se vea.

## Consecuencias

- ✅ `./mvnw verify` compila y prueba toda la plataforma.
- ✅ Añadir un módulo es añadir una carpeta y una línea en el `pom.xml` padre.
- ⚠️ Riesgo de acoplar módulos por comodidad. Lo evitan las reglas de ArchUnit y la revisión de `shared-kernel`.

## Referencias

- Eric Evans, *Domain-Driven Design*: bounded contexts y shared kernel.
- Maven: *Multi-module projects* y *dependencyManagement*.
