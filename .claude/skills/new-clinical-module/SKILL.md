---
name: new-clinical-module
description: Scaffold a new clinical module (e.g. inpatient, obstetrics, primary-care) or a new microservice inside an existing module, following the hexagonal layout. Use when asked to add a hospital module or service.
---

# Add a clinical module or service

Inputs: `<module>` (kebab-case directory, e.g. `inpatient`) and `<service>` (e.g. `admission`). The Java package segment is the module name without hyphens (`primary-care` → `primarycare`).

Check `docs/roadmap.md` first: only scaffold a module or service that belongs to the current phase.

## 1. Maven

- **New module:** create `<module>/pom.xml` with `packaging` `pom`, parent `hospital-care-platform`, `artifactId` `<module>`, and add `<module>` to `<modules>` in the root `pom.xml`. Use `emergency/pom.xml` as the reference.
- **New service:** create `<module>/<service>-service/pom.xml` with parent `<module>`, `artifactId` `<module>-<service>-service`, and add it to the module's `<modules>`. Use `emergency/arrival-service/pom.xml` as the reference: `shared-kernel`, `spring-boot-starter`, and test dependencies `spring-boot-starter-test` and `archunit-junit5`. Add technology starters only when a use case needs them.

## 2. Packages

Under `src/main/java/com/hospitalcare/<module>/<service>/` create:

```
<Service>ServiceApplication.java
domain/package-info.java
application/port/in/package-info.java
application/port/out/package-info.java
application/service/package-info.java
adapter/in/package-info.java
adapter/out/package-info.java
```

Each `package-info.java` has a one-line Javadoc describing the package, as in `arrival-service`. Add `src/main/resources/application.yml` with `spring.application.name: <module>-<service>-service`.

## 3. Tests

Under `src/test/java/com/hospitalcare/<module>/<service>/`:

- `<Service>ServiceApplicationTest`: context smoke test.
- `HexagonalArchitectureTest`: copy it from `arrival-service` and change only the base package.

## 4. Module isolation

- Never import code from another clinical module. Share only `shared-kernel` types and Kafka event contracts.
- Integration with other modules happens through events (e.g. `inpatient` consumes `AdmissionDecided`).

## 5. Documentation

- Create an ADR with the `new-adr` skill when the module introduces a new decision.
- Update the tree in `docs/architecture.md` §1 and add a section to `docs/roadmap.md`.

## 6. Verify

```bash
./mvnw -pl <module>/<service>-service -am verify
```

The build must pass, including the ArchUnit rules.
