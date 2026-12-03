# Quarkus Flow Labs

Build one evolving incident workflow while learning how Quarkus Flow makes
tasks, state transitions, integration boundaries, validation, and fallback
behavior explicit.

## Available labs

| Stage | What you will learn | Time |
|---|---|---:|
| [1 · First workflow](labs/01-first-workflow/README.md) | Define, execute, and inspect a Java DSL workflow | 10 minutes |
| [2 · Deterministic triage](labs/02-deterministic-triage/README.md) | Add visible classification and routing decisions | 15 minutes |
| [3 · AI-assisted analysis](labs/03-ai-assisted-analysis/README.md) | Bound an AI call with typed output, deterministic validation, and fallback | 15 minutes |

Each stage starts from an immutable Git checkpoint. The lab guides identify
the checkpoint, prepared scaffolding, participant work, and validation steps.

## Prerequisites

- Git
- OpenJDK 21 or newer
- A terminal and Java-capable editor

The Maven Wrapper and required project dependencies are supplied by the
repository. Stage 3 can be completed and validated without an API key,
network access, or model cost; its live model check is optional.

