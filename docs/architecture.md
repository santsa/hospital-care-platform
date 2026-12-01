# Arquitectura

Este documento explica **cómo está organizada la plataforma y por qué**. Las decisiones concretas están razonadas en los [ADR](adr/).

## 1. Visión general

La plataforma se divide en **módulos clínicos** (bounded contexts en terminología DDD). Cada módulo agrupa uno o varios **microservicios**, y cada microservicio sigue una **arquitectura hexagonal**.

```
hospital-care-platform/
├── pom.xml                   POM padre (Spring Boot 4.2, versiones comunes)
├── shared-kernel/            Tipos mínimos compartidos por todos los módulos
├── emergency/                Módulo de urgencias (el primero)
│   ├── arrival-service/      Llegada y registro del paciente
│   ├── (triage-service/)     Paso 3: triaje Manchester (con apoyo de IA)
│   └── (consultation-service/) Paso 4: consulta, pruebas previas y decisión de ingreso
├── (inpatient/)              Futuro: hospitalización
├── (obstetrics/)             Futuro: obstetricia
├── (primary-care/)           Futuro: atención primaria
├── infrastructure/           docker-compose local, IaC para AWS
└── docs/                     Esta documentación y los ADR
```

## 2. El circuito de urgencias

```mermaid
sequenceDiagram
    actor P as Paciente
    participant A as arrival-service
    participant K as Kafka
    participant T as triage-service
    participant C as consultation-service
    participant F as Servidor FHIR R4
    participant IA as LLM (Claude / Ollama / Bedrock)

    P->>A: Llega a urgencias (POST /arrivals)
    A->>F: Crea/actualiza Patient y Encounter
    A->>K: PatientArrived
    K->>T: PatientArrived
    T->>IA: Sugerencia de discriminador (opcional)
    T->>T: Reglas Manchester (dominio decide)
    T->>K: PatientTriaged (prioridad 1-5)
    K->>C: PatientTriaged
    C->>F: Lee Observation (analíticas) y Condition (diagnósticos previos)
    C->>C: Decisión: ingreso / alta / observación
    C->>K: AdmissionDecided
```

Cada flecha hacia Kafka es un **evento de dominio** publicado. Los servicios no se llaman entre sí directamente: así un módulo futuro (p. ej. hospitalización) puede escuchar `AdmissionDecided` sin que urgencias sepa que existe.

### Triaje Manchester en una tabla

| Nivel | Color | Nombre | Tiempo máximo de atención |
|---|---|---|---|
| 1 | 🔴 Rojo | Inmediato | 0 min |
| 2 | 🟠 Naranja | Muy urgente | 10 min |
| 3 | 🟡 Amarillo | Urgente | 60 min |
| 4 | 🟢 Verde | Normal | 120 min |
| 5 | 🔵 Azul | No urgente | 240 min |

El sistema Manchester elige un **diagrama de presentación** (p. ej. "dolor torácico") y recorre sus **discriminadores** (p. ej. "dolor intenso", "compromiso de vía aérea") de más a menos grave. El primero que se cumple fija la prioridad.

## 3. Arquitectura hexagonal dentro de cada microservicio

```
com.hospitalcare.emergency.triage
├── domain/            Modelo y reglas de negocio. Java puro.
├── application/
│   ├── port/in/       Casos de uso que ofrece el servicio (interfaces)
│   ├── port/out/      Lo que el servicio necesita del exterior (interfaces)
│   └── service/       Implementación de los casos de uso
└── adapter/
    ├── in/web/        Controladores REST
    ├── in/messaging/  Consumidores Kafka
    ├── out/fhir/      Cliente FHIR R4
    ├── out/messaging/ Productores Kafka
    └── out/ai/        Spring AI
```

**Regla de dependencias:** las flechas siempre apuntan hacia dentro.

```
adapter ──▶ application ──▶ domain
```

- El **dominio** no sabe que existen Spring, Kafka ni FHIR. Se prueba con JUnit puro y tests muy rápidos.
- La **aplicación** orquesta: recibe una petición por un puerto de entrada, usa el dominio y habla con el exterior por puertos de salida.
- Los **adaptadores** son intercambiables. Cambiar Claude por Ollama, o Kafka por otra cosa, es escribir otro adaptador sin tocar el dominio.

¿Por qué hexagonal? Ver [ADR-0002](adr/0002-arquitectura-hexagonal.md). Las reglas se comprueban en cada build con ArchUnit ([ADR-0005](adr/0005-spring-boot-4-y-archunit.md)).

## 4. Dónde encajan FHIR y la IA

**FHIR R4** es el idioma con el que hablamos con el resto del ecosistema sanitario. Lo tratamos como un formato externo: un adaptador traduce entre `org.hl7.fhir.r4.model.Patient` y nuestro `Patient` de dominio. Así el dominio sigue siendo simple y no depende de una librería enorme.

| Concepto del dominio | Recurso FHIR R4 |
|---|---|
| Paciente | `Patient` |
| Episodio de urgencias | `Encounter` (class = `EMER`) |
| Prioridad de triaje | `Observation` o `Encounter.priority` |
| Analíticas | `Observation` (category = `laboratory`) |
| Diagnósticos previos | `Condition` |
| Decisión de ingreso | `Encounter.hospitalization` + evento |

**La IA** es un adaptador de salida más (`port.out.TriageAdvisor`, por ejemplo). Propone; el dominio decide. Si el LLM no responde o devuelve algo incoherente, el servicio sigue funcionando con las reglas deterministas. El proveedor (Claude, Ollama o Bedrock) se elige por configuración gracias a Spring AI.

## 5. Cómo se añade un módulo nuevo

Ejemplo: hospitalización (`inpatient`).

1. Crear la carpeta `inpatient/` con su(s) servicio(s) siguiendo la misma estructura hexagonal.
2. Escuchar los eventos que le interesen (p. ej. `AdmissionDecided`) desde un adaptador `in/messaging`.
3. Publicar sus propios eventos (p. ej. `PatientDischarged`).
4. No importar nunca código de `emergency/`. Lo único compartido es `shared-kernel` y los contratos de eventos.
5. Añadir su ADR y su sección al roadmap.

Los tests de ArchUnit fallarán si un módulo importa código de otro.

## 6. Seguridad

Spring Security 7 como *resource server* OAuth2/JWT. Roles orientativos: `ADMISSION_CLERK`, `TRIAGE_NURSE`, `PHYSICIAN`. Se introduce de forma básica en el paso 2 y se amplía después.

## 7. Despliegue

En local, `docker-compose` levanta Kafka y un servidor HAPI FHIR R4. En AWS (último paso) se evaluará ECS Fargate + Amazon MSK + HealthLake o HAPI en contenedor, con su propio ADR.
