# Repository structure

This repository separates the time-boxed learning experience from the broader demonstration application.

## Top-level layout

```text
labs/       Hands-on instructions for a 75-minute learning path
solution/   Completed application produced by the hands-on labs
demo/       Full pre-coded showcase with advanced capabilities
scenarios/  Synthetic incident fixtures shared by solution and demo
docs/       Project records, architecture, and technical findings
```

## Learning labs

The `labs/` directory contains instructions rather than copied Java projects. The five stages operate on one evolving application and target 75 minutes in total, with a hard ceiling of 90 minutes:

```text
labs/
  01-first-workflow/
  02-deterministic-triage/
  03-ai-assisted-analysis/
  04-event-driven-approval/
  05-durable-execution/
```

Each stage will define its objective, estimated time, required changes, validation command, expected result, and recovery checkpoint.

## Hands-on solution

The `solution/` directory contains exactly the completed state produced by the five hands-on stages. It must remain understandable without the advanced demo implementation.

The solution may include prepared scaffolding needed to keep the exercise within its time box. Prepared code must be identified in the lab instructions so that readers can distinguish supplied infrastructure from the concepts they implement.

## Full demo

The `demo/` directory contains the pre-coded showcase. It starts from the same incident-triage use case but may include capabilities intentionally excluded from the timed exercises, including:

- OIDC authentication and role-based approval;
- richer AI orchestration;
- retries, timeouts, fallbacks, and error routing;
- fuller observability and operational dashboards;
- comprehensive automated tests; and
- container and Kubernetes deployment configuration.

The demo is a reference implementation and presentation asset. It is not part of the 75-minute completion requirement and must not be described as a production incident-management product.

## Shared scenarios

The `scenarios/` directory contains fictional, non-sensitive incident reports, service metadata, log excerpts, metrics summaries, expected test outcomes, and approval events.

Both applications may consume these fixtures. Runtime Java code should not be extracted into a shared module solely to eliminate small duplication between educational and demonstration code. A shared module requires its own architectural justification.

## Project documentation

Project material belongs under `docs/`:

```text
docs/
  architecture/  Current system design and diagrams
  decisions/     Immutable decision records and superseding decisions
  ideation/      Evaluated use cases and editorial exploration
  spikes/        Reproducible technical investigations and conclusions
```

Delivery and contribution instructions may live directly under `docs/` when they apply to the whole repository rather than one category.

## Checkpoints

The hands-on progression will use immutable, versioned Git tags instead of copied stage directories. Planned checkpoint names are:

```text
v1.0-lab-start
v1.0-lab-1-complete
v1.0-lab-2-complete
v1.0-lab-3-complete
v1.0-lab-4-complete
v1.0-lab-5-complete
v1.0-demo-complete
```

Tags are created only after the corresponding state passes its validation criteria. Published tags are not moved; corrections use a new version prefix.

## Change boundaries

- Lab instructions and the hands-on solution must change together when reader steps or expected results change.
- Demo-only capabilities must not silently increase hands-on prerequisites or duration.
- Scenario changes must be validated against both applications once both exist.
- Major structural changes require an approved decision before files are moved or responsibilities are combined.
