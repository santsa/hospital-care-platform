# hospital-care-platform

Plataforma hospitalaria modular construida **paso a paso como guía de estudio**.

El primer módulo simula el **circuito de urgencias hospitalarias**:

```
Llegada del paciente → Triaje Manchester → Consulta (analíticas y diagnósticos previos) → Decisión de ingreso o alta
```

La plataforma está pensada para crecer con nuevos módulos (hospitalización, obstetricia, atención primaria…) sin tocar los existentes.

## Stack

| Área | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4, Spring Security 7 |
| IA | Spring AI 2.0 con proveedor configurable (Claude, Ollama, Amazon Bedrock) |
| Interoperabilidad clínica | HL7 FHIR R4 (HAPI FHIR) |
| Mensajería | Apache Kafka |
| Arquitectura | Hexagonal (puertos y adaptadores), un microservicio por paso del circuito |
| Metodología | TDD |
| Despliegue | AWS |

## Cómo leer este repositorio

Cada avance llega en un **pull request pequeño** y cada decisión importante queda explicada en un ADR (*Architecture Decision Record*).

1. [`docs/architecture.md`](docs/architecture.md): la visión general y cómo encajan las piezas.
2. [`docs/roadmap.md`](docs/roadmap.md): el orden en que se construye todo y en qué paso estamos.
3. [`docs/adr/`](docs/adr/): el *porqué* de cada decisión, en orden cronológico.
4. El historial de PRs: cada uno es una lección.

## Estado

🚧 Paso 1: cimientos y documentación. Consulta el [roadmap](docs/roadmap.md).

```bash
./mvnw verify   # requiere Java 21
```

> Proyecto educativo. Los datos clínicos son ficticios y el sistema no está pensado para uso asistencial real.
