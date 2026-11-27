# Project charter

## Purpose

Create an IBM Developer learning path that teaches developers how to build an AI-assisted, event-driven, and durable incident-triage workflow with Quarkus Flow.

The project delivers two related artifacts:

- a focused hands-on path that can be completed in 75 minutes, with a hard ceiling of 90 minutes; and
- a full pre-coded demo that shows advanced security, resilience, observability, testing, and deployment patterns without adding them to the timed exercise.

## Target audience

The learning path is for Java developers who:

- understand core Java, Maven, JSON, and REST APIs;
- have used Quarkus development mode or can follow basic Quarkus commands; and
- want a practical introduction to workflow orchestration.

No prior experience with Quarkus Flow, workflow engines, Kafka, CloudEvents, LangChain4j, or AI application development is required.

## Reader prerequisites

Prerequisite installation and initial container-image downloads are outside the 75-minute instructional time.

Readers need:

- Git;
- a vendor-neutral OpenJDK 21 installation with `JAVA_HOME` configured;
- a working Podman environment available to Quarkus Dev Services;
- an OpenAI API key for the AI-assisted stage; and
- a terminal and Java-capable editor or IDE.

The Maven wrapper is supplied by the repository. GraalVM, native-image tooling, a locally installed Kafka broker, and a locally installed database are not required.

## Learning outcomes

After completing the hands-on path, a reader should be able to:

1. Define and execute a Quarkus Flow workflow.
2. Invoke deterministic Java tasks and branch on workflow state.
3. Add bounded OpenAI analysis with structured, validated output.
4. Publish, consume, and correlate approval events through Kafka and CloudEvents.
5. Persist a waiting workflow and recover it after an application restart.

The path emphasizes that Quarkus Flow controls orchestration, Java controls deterministic policy, and AI provides bounded analysis rather than autonomous operational authority.

## Hands-on scope

The five stages operate on one evolving application under `solution/`:

| Stage | Outcome | Target time |
|---|---|---:|
| 1 | Run and inspect the first incident workflow | 10 minutes |
| 2 | Add deterministic classification and branching | 15 minutes |
| 3 | Add structured OpenAI analysis | 15 minutes |
| 4 | Add Kafka-based human approval and correlation | 20 minutes |
| 5 | Demonstrate durable waiting and recovery | 15 minutes |

Prepared scaffolding, fixtures, tests, and configuration keep the work focused on Quarkus Flow rather than boilerplate.

## Demo scope

The optional application under `demo/` is a pre-coded showcase. It may add:

- OIDC authentication and role-based approval;
- richer AI orchestration and validation;
- retries, timeouts, fallbacks, and error routing;
- workflow traces, metrics, logs, and dashboards;
- comprehensive automated tests; and
- container and Kubernetes deployment material.

The demo illustrates production-oriented patterns but is not presented as a production incident-management product.

## Infrastructure policy

Infrastructure needed in development and tests must be provisioned automatically through Quarkus Dev Services wherever supported. Podman is the only documented and validated container runtime.

Readers must not manually install or configure Kafka, PostgreSQL, Keycloak, or an observability stack to run the repository in development mode. OpenAI is the only externally hosted runtime API required by the learning path.

Automated tests must use deterministic AI substitutes and must not consume OpenAI API credits.

## Delivery principles

- GitHub Issues, native sub-issues, milestones, and pull requests are the system of record.
- Every independently reviewable deliverable has one primary sub-issue and one focused pull request.
- Major product, editorial, architecture, dependency, scope, and workflow decisions require explicit approval.
- Technical uncertainty is resolved through time-boxed spikes before tutorial implementation depends on it.
- Incident data is fictional, inspectable, and free of credentials or personal information.
- Lab instructions and the completed solution are validated together from a clean environment.

## Non-goals

The project does not aim to:

- replace an incident-management or observability product;
- execute real remediation commands against infrastructure;
- teach Kafka, Kubernetes, OpenID Connect, or OpenTelemetry comprehensively;
- compare AI providers or workflow engines;
- require native compilation; or
- provide production credentials or production infrastructure configuration.

## Success criteria

The project is successful when:

- a prepared Java developer can complete the five hands-on stages in no more than 90 minutes;
- the hands-on solution runs using OpenJDK 21, Podman, Dev Services, and an OpenAI API key;
- tests run without an OpenAI API key or paid API calls;
- each published command and checkpoint is reproducible from a clean clone;
- the demo can present the end-to-end scenario in approximately 10 to 15 minutes; and
- IBM Developer editorial and technical reviews can trace implementation choices back to GitHub decisions and evidence.
