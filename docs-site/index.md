# Quarkus Flow Labs

Build one evolving incident workflow while learning how Quarkus Flow makes
tasks, state transitions, integration boundaries, validation, and fallback
behavior explicit.

## What Quarkus Flow does

Quarkus Flow lets Java applications define and run stateful workflows whose
orchestration remains visible in the application model. A workflow describes
how work moves from one named task to the next while carrying its data forward.

In practice, a Flow makes the important coordination decisions explicit:

- **tasks** identify each unit of work;
- **workflow state** records the input and the result of each step;
- **transitions and branches** show what runs next and why;
- **integration boundaries** isolate calls to Java services, AI models, or
  external systems; and
- **validation and fallback paths** keep failures visible and controlled.

The labs build these ideas incrementally in one incident-triage application,
starting with a state update, adding deterministic routing, and then introducing
a bounded AI analysis step with validation and fallback.

## Available labs

| Stage | What you will learn | Time |
|---|---|---:|
| [1 · First workflow](labs/01-first-workflow/README.md) | Define, execute, and inspect a Java DSL workflow | 10 minutes |
| [2 · Deterministic triage](labs/02-deterministic-triage/README.md) | Add visible classification and routing decisions | 15 minutes |
| [3 · AI-assisted analysis](labs/03-ai-assisted-analysis/README.md) | Bound an AI call with typed output, deterministic validation, and fallback | 15 minutes |
| [4 · Event-driven approval](labs/04-event-driven-approval/README.md) | Emit an approval event, wait, correlate the callback, and route the decision | 20 minutes |
| [5 · Durable recovery](labs/05-durable-execution/README.md) | Persist an approval wait and resume it after an application restart | 15 minutes |

Each stage starts from an immutable Git checkpoint. The lab guides identify
the checkpoint, prepared scaffolding, participant work, and validation steps.

## Prerequisites

- Git
- OpenJDK 21 or newer
- A terminal and Java-capable editor
- Podman for the Kafka and PostgreSQL Dev Services in Stages 4 and 5

The Maven Wrapper and required project dependencies are supplied by the
repository. Stage 3 can be completed and validated without an API key,
network access, or model cost; its live model check is optional.
Stage 4 also needs no API key, but Podman must be running. Pull the Kafka image
before timing the exercise. Stage 5 uses an offline deterministic recovery
profile; pull both the Kafka and PostgreSQL images before timing it.

