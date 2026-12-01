# ADR-0004: Código en inglés, documentación en español

- **Estado:** Aceptado
- **Fecha:** 2026-12-01

## Contexto

El tutorial es para un lector hispanohablante, pero el código convive con FHIR, Spring y Kafka, cuyos términos están en inglés (`Patient`, `Encounter`, `Observation`). Mezclar idiomas en el código (`PacienteEncounterMapper`) resulta confuso.

## Decisión

- **Inglés:** código, nombres de paquetes, clases, métodos, eventos, API REST y mensajes de commit.
- **Español:** README, `docs/`, ADR, descripciones de PR y comentarios didácticos.
- Los términos clínicos se traducen la primera vez que aparecen en la documentación (p. ej. *Encounter = episodio asistencial*).

## Alternativas consideradas

- **Todo en español:** choca con FHIR y con las librerías; el código parecería traducido a medias.
- **Todo en inglés:** el tutorial perdería claridad para su lector principal.

## Consecuencias

- ✅ El código encaja con el vocabulario FHIR y con el resto del ecosistema.
- ✅ La explicación llega en el idioma del lector.
- ⚠️ Hay que mantener un pequeño glosario en la documentación conforme aparezcan términos.
