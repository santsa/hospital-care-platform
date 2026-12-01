# hospital-care-platform

Plataforma hospitalaria modular basada en microservicios, arquitectura hexagonal e interoperabilidad HL7 FHIR R4.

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

## Documentación

- [Arquitectura](docs/architecture.md)
- [Roadmap](docs/roadmap.md)
- [Architecture Decision Records](docs/adr/)

## Compilación

Requisitos: Java 21.

```bash
./mvnw verify
```

## Estado

En desarrollo. Ver [roadmap](docs/roadmap.md).

> Los datos clínicos son ficticios. El sistema no está certificado para uso asistencial.
