# Compatibility baseline spike

GitHub issue: [#13](https://github.com/learn-quarkus/quarkus-flow-labs/issues/13)

## Question

Which released Quarkus and Quarkus Flow versions provide a reproducible OpenJDK 21 baseline for the labs and demo?

## Result

**Supported.** Quarkus 3.40.1.2 and Quarkus Flow 1.4.0 compile, start in development mode, and execute a Java DSL workflow test on vendor-neutral OpenJDK 21.

No compatibility change or scope decision is required before the remaining spikes proceed.

## Validated baseline

| Component | Validated version |
|---|---|
| OpenJDK | 21.0.7, Homebrew OpenJDK build |
| Maven wrapper | 3.9.10 |
| Quarkus | 3.40.1.2 |
| Quarkus Flow | 1.4.0 |
| Open Workflow SDK | 7.35.4.Final, resolved transitively |
| Podman client | 5.8.2 |
| Podman Linux VM/server | 5.3.2, Linux arm64 |

The sample imports both the Quarkus and Quarkus Flow BOMs. The Quarkus BOM controls the Quarkus runtime dependencies at 3.40.1.2; the Flow BOM controls Quarkus Flow modules at 1.4.0.

## Experiment

The committed `sample-app` contains:

- a Maven wrapper pinned to Maven 3.9.10;
- Maven Enforcer rules requiring Java 21 and Maven 3.9.x;
- one CDI-discovered Java DSL workflow;
- one `@QuarkusTest` that executes the compiled workflow and asserts its output; and
- released dependencies only.

The workflow deliberately has no REST or infrastructure integration. Those concerns belong to their focused spikes.

## Reproduce

Confirm that Maven sees OpenJDK 21:

```bash
cd docs/spikes/13-compatibility-baseline/sample-app
./mvnw --version
```

The output must report Java 21. Then run:

```bash
./mvnw test
./mvnw quarkus:dev -Ddebug=false
```

Development mode should register `dev.learnquarkus.flow.HelloWorkflow`, warm it up, and report Quarkus 3.40.1.2. Stop it with `Ctrl+C`.

## Podman preflight

The baseline spike does not start an unrelated container. It verifies the Podman prerequisite with:

```bash
podman --version
podman info
podman system connection list
```

On macOS, a Podman machine must be running and a connection must be usable before a later Dev Services spike starts Kafka or PostgreSQL. The validated environment used a remote Podman Linux VM on arm64.

## Evidence

### Maven wrapper and Java

`./mvnw --version` reported Maven 3.9.10 running on OpenJDK 21.0.7.

### Toolchain enforcement

The Enforcer rules passed on OpenJDK 21. Running `./mvnw validate` with the host's default OpenJDK 25 failed as intended because version 25 is outside `[21,22)`.

### Workflow test

`./mvnw -B test` completed successfully:

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The runtime registered the workflow and completed its `set` task with:

```json
{"message":"hello from Quarkus Flow"}
```

### Development mode

`./mvnw quarkus:dev -Ddebug=false` started successfully on OpenJDK 21 and reported:

```text
compatibility-baseline 1.0.0-SNAPSHOT on JVM
(powered by Quarkus 3.40.1.2)
Profile dev activated. Live Coding activated.
```

### Resolved core dependencies

The dependency tree resolved:

```text
io.quarkiverse.flow:quarkus-flow:1.4.0
io.quarkus:quarkus-arc:3.40.1.2
io.quarkus:quarkus-jackson:3.40.1.2
io.quarkus:quarkus-junit:3.40.1.2
io.serverlessworkflow:serverlessworkflow-api:7.35.4.Final
io.serverlessworkflow:serverlessworkflow-impl-core:7.35.4.Final
```

## Findings

- OpenJDK 21 is sufficient for JVM development and tests; native-image tooling is not needed.
- The current Quarkus 3.40 LTS micro release works with Quarkus Flow 1.4.0 despite the Flow release having been built against the immediately preceding 3.40.1.1 micro release.
- Quarkus 3.40 uses `io.quarkus:quarkus-junit`; the former `quarkus-junit5` coordinate is relocated and should not be copied into the labs.
- The standard Quarkus Maven plugin build and code-generation goals are required for a normal application and development mode.
- The core Flow extension does not require Podman. Podman becomes relevant when Dev Services provision Kafka, PostgreSQL, Keycloak, or observability components.

## Recommendation

Proceed with the remaining technical spikes using:

- OpenJDK 21 only;
- Maven wrapper 3.9.10;
- Quarkus 3.40.1.2;
- Quarkus Flow BOM 1.4.0; and
- Podman as the sole Dev Services container runtime.

Reconfirm the latest supported micro versions immediately before publication, but do not adopt a new major or minor stream without a separate compatibility decision.

## Sources

- [Quarkus Flow compatibility and module maturity](https://github.com/quarkiverse/quarkus-flow)
- [Quarkus Flow getting started](https://docs.quarkiverse.io/quarkus-flow/dev/getting-started.html)
- [Quarkus Flow testing](https://docs.quarkiverse.io/quarkus-flow/dev/test-debug.html)
- [Quarkus release streams](https://quarkus.io/releases/)
