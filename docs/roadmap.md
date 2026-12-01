# Roadmap

El proyecto avanza en **pasos**, y cada paso en **PRs pequeños**. Cada PR es una lección: explica qué se hace, por qué, y enlaza su ADR cuando hay una decisión nueva.

Leyenda: ✅ hecho · 🚧 en curso · ⏳ pendiente

## Paso 1: Cimientos y documentación 🚧

| PR | Contenido | Estado |
|---|---|---|
| 1 | README, `CLAUDE.md`, `architecture.md`, este roadmap, ADR 0001-0004 | ✅ |
| 2 | Esqueleto Maven multimódulo (`shared-kernel` + `emergency/arrival-service`), Maven Wrapper, reglas de ArchUnit, ADR 0005 | 🚧 |
| 3 | `docker-compose` con Kafka (modo KRaft) y HAPI FHIR R4 para desarrollo local | ⏳ |

**Qué aprenderás:** qué es un ADR, cómo se organiza un monorepo con varios bounded contexts, cómo se hacen cumplir las reglas de arquitectura con tests.

## Paso 2: Llegada a urgencias (`arrival-service`) con TDD ⏳

1. Dominio guiado por tests: `Patient`, `EmergencyEncounter`, invariantes (rojo → verde → refactor).
2. Puerto de entrada `RegisterArrivalUseCase` y servicio de aplicación.
3. Adaptador REST `POST /arrivals`.
4. Adaptador FHIR: `Patient` y `Encounter` en HAPI FHIR.
5. Adaptador Kafka: publicar `PatientArrived`.
6. Spring Security básico (JWT, rol `ADMISSION_CLERK`).
7. Tests de integración con Testcontainers.

**Qué aprenderás:** TDD de verdad, puertos y adaptadores, mapeo dominio ↔ FHIR, eventos de dominio.

## Paso 3: Triaje Manchester con IA (`triage-service`) ⏳

1. Dominio: diagramas de presentación, discriminadores y prioridades (reglas deterministas, muy testeadas).
2. Consumir `PatientArrived` desde Kafka.
3. Puerto `TriageAdvisor` y adaptador Spring AI 2.0.
4. Proveedor configurable por perfil: Claude, Ollama y Bedrock.
5. Comportamiento si la IA falla (fallback a reglas).
6. Publicar `PatientTriaged`.

**Qué aprenderás:** por qué la IA va fuera del núcleo, cómo cambiar de proveedor sin tocar el dominio, cómo testear código que usa LLMs.

## Paso 4: Consulta, decisión de ingreso y AWS ⏳

Se detallará al terminar el paso 3. Incluirá la lectura de `Observation` y `Condition` desde FHIR, la decisión de ingreso, el evento `AdmissionDecided` y el despliegue en AWS.

## Más allá: otros módulos ⏳

- `inpatient`: hospitalización (escucha `AdmissionDecided`).
- `obstetrics`: urgencias obstétricas y paritorio.
- `primary-care`: atención primaria y derivaciones.

Ver [architecture.md §5](architecture.md#5-cómo-se-añade-un-módulo-nuevo).
