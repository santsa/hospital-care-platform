# ADR-0005: Spring Boot 4.2 como base y ArchUnit para vigilar la arquitectura

- **Estado:** Aceptado
- **Fecha:** 2026-12-01

## Contexto

Necesitamos un esqueleto que compile desde el primer día y una forma de asegurar que las reglas de [ADR-0002](0002-arquitectura-hexagonal.md) se cumplen sin depender de la memoria de nadie. Una regla que solo está escrita en un documento acaba rompiéndose.

## Decisión

- El POM padre hereda de `spring-boot-starter-parent` **4.2.0** (última versión estable a fecha de este ADR). Así todas las librerías de Spring, Jackson, JUnit, Mockito, etc. tienen versiones compatibles entre sí.
- **Maven Wrapper** (`./mvnw`, Maven 3.9.11): cualquiera compila con la misma versión de Maven sin instalar nada.
- **ArchUnit** (1.5.1) con tres reglas por servicio, ejecutadas como tests normales:
  1. Las dependencias apuntan hacia dentro (`onionArchitecture`).
  2. El dominio no depende de Spring, FHIR, Kafka, Jackson ni Jakarta.
  3. Los adaptadores de entrada no usan adaptadores de salida.
- Las reglas usan `allowEmptyShould(true)` porque los paquetes aún están vacíos. Vigilan desde ya y se activan solas en cuanto aparece código.
- El servicio arranca solo con `spring-boot-starter`. Web, Kafka, FHIR y Security se añaden en la fase 2, cada uno cuando lo requiera un test.

## Alternativas consideradas

- **Gestionar versiones a mano con un BOM propio:** más control, más mantenimiento, sin beneficio claro mientras Spring Boot cubra las dependencias.
- **Revisión manual de la arquitectura en los PR:** no escala y falla en silencio.
- **Módulos Maven separados por capa (`arrival-domain`, `arrival-adapter`…):** el compilador impediría las dependencias prohibidas, pero triplica los `pom.xml` desde el principio. Si el proyecto crece, podemos migrar a ese modelo con un nuevo ADR.

## Consecuencias

- ✅ `./mvnw verify` falla si alguien mete Spring en el dominio. Verificado: una clase `@Component` en `domain` rompe el build con un mensaje explícito.
- ✅ Cada servicio nuevo copia `HexagonalArchitectureTest` y queda protegido.
- ⚠️ Las reglas están duplicadas por servicio. Cuando haya un segundo servicio, se extraerán a un módulo de test compartido.

## Referencias

- https://www.archunit.org/userguide/html/000_Index.html (sección *Architectures*).
- Spring Boot 4: *dependency management* y `spring-boot-starter-parent`.
