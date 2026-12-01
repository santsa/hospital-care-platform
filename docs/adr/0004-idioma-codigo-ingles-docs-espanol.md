# ADR-0004: Código en inglés, documentación en español

- **Estado:** Aceptado
- **Fecha:** 2026-12-01

## Contexto

El equipo y los usuarios de la documentación son hispanohablantes, pero el código convive con FHIR, Spring y Kafka, cuyos términos están en inglés (`Patient`, `Encounter`, `Observation`). Mezclar idiomas en el código (`PacienteEncounterMapper`) resulta confuso.

## Decisión

- **Inglés:** código, nombres de paquetes, clases, métodos, eventos, API REST y mensajes de commit.
- **Español:** README, `docs/`, ADR, descripciones de PR y Javadoc explicativo.
- Los términos clínicos se traducen la primera vez que aparecen en la documentación (p. ej. *Encounter = episodio asistencial*).

## Alternativas consideradas

- **Todo en español:** choca con FHIR y con las librerías; el código parecería traducido a medias.
- **Todo en inglés:** válido, pero reduce la claridad para el equipo actual.

## Consecuencias

- ✅ El código encaja con el vocabulario FHIR y con el resto del ecosistema.
- ✅ La documentación se escribe en el idioma del equipo.
- ⚠️ Hay que mantener un pequeño glosario en la documentación conforme aparezcan términos.
