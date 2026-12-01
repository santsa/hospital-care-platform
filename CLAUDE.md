# CLAUDE.md

Instrucciones para asistentes de IA (y para humanos) que trabajen en este repositorio.

## Qué es este proyecto

Una plataforma hospitalaria modular basada en microservicios. El primer módulo es urgencias (`emergency`). Lee primero `docs/architecture.md` y `docs/roadmap.md`.

## Forma de trabajar

- **Pasos pequeños.** Un PR resuelve una sola cosa y se puede revisar en pocos minutos.
- **Explica cada decisión.** Toda decisión de arquitectura, librería o convención se documenta como ADR en `docs/adr/` (ver plantilla `0000-plantilla.md`). El PR enlaza su ADR.
- **TDD estricto en el dominio.** Rojo → verde → refactor. El test se escribe antes que el código de producción.
- **No adelantar fases del roadmap.** Si algo pertenece a una fase posterior, se anota en el roadmap y no se implementa.

## Reglas de arquitectura (no negociables)

- Arquitectura hexagonal en cada microservicio: `domain` → `application` → `adapter`.
- `domain` es Java puro: **sin** Spring, FHIR, Kafka, Jackson ni anotaciones de framework.
- `application` define los puertos (`port.in`, `port.out`) y los casos de uso. Solo depende de `domain`.
- `adapter` implementa los puertos (REST, Kafka, FHIR, IA, persistencia). Es el único sitio donde aparece la tecnología.
- La IA (Spring AI) es **siempre un adaptador de salida**. Nunca toma decisiones clínicas sola: el dominio valida y tiene la última palabra.
- FHIR R4 es el formato de intercambio con el exterior, no el modelo de dominio. Se traduce en los adaptadores.
- Un módulo clínico nuevo (p. ej. `inpatient`) no puede depender del código de otro módulo. Solo comparten `shared-kernel` y eventos publicados en Kafka.
- Las reglas se verifican con tests de ArchUnit.

## Convenciones

- Código, nombres de clases, paquetes, commits y API: **inglés**.
- Documentación y ADR: **español**.
- Ni el repositorio ni las descripciones de PR llevan tono de tutorial: nada de secciones tipo "qué aprenderás" o "qué estudiar". Formato profesional estándar.
- Paquete raíz: `com.hospitalcare.<modulo>.<servicio>`.
- Commits con [Conventional Commits](https://www.conventionalcommits.org/es/) (`feat:`, `test:`, `docs:`, `refactor:`, `chore:`).
- Datos de pacientes siempre ficticios.

## Comandos

Requisitos: Java 21. Maven no hace falta, se usa el wrapper.

```bash
./mvnw verify                                   # compila y pasa todos los tests (incluidas las reglas ArchUnit)
./mvnw -pl emergency/arrival-service -am verify  # solo un servicio y lo que necesita
./mvnw -pl emergency/arrival-service spring-boot:run
```

Cada servicio nuevo incluye su propio `HexagonalArchitectureTest` con el paquete base ajustado.
