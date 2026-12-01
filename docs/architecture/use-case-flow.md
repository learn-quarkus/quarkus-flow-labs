# Incident-triage use case and module flow

This document shows how the hands-on labs, completed solution, full demo, shared scenarios, and runtime services fit together.

## Repository modules

```text
┌──────────────────────────────────────────────────────────────────┐
│                    quarkus-flow-labs                             │
├──────────────────────────────────────────────────────────────────┤
│                                                                  │
│  ┌───────────────┐       instructions       ┌─────────────────┐  │
│  │    labs/      │ ───────────────────────▶ │   solution/     │  │
│  │               │                          │                 │  │
│  │ 01 First Flow │                          │ 75-minute       │  │
│  │ 02 Rules      │                          │ hands-on app    │  │
│  │ 03 OpenAI     │                          │                 │  │
│  │ 04 Kafka      │                          └────────┬────────┘  │
│  │ 05 Recovery   │                                   │           │
│  └───────────────┘                                   │ basis for │
│                                                      ▼           │
│                                             ┌─────────────────┐  │
│                                             │     demo/       │  │
│                                             │                 │  │
│                                             │ Full pre-coded  │  │
│                                             │ showcase        │  │
│                                             └────────┬────────┘  │
│                                                      │           │
│  ┌───────────────┐          shared by                │           │
│  │  scenarios/   │ ────────────────────────┬─────────┘           │
│  │               │                         │                     │
│  │ Incidents     │ ────────────────────────┘                     │
│  │ Logs          │                                               │
│  │ Metrics       │       ┌──────────────────────────────────┐    │
│  │ Runbooks      │       │              docs/               │    │
│  │ AI responses  │       │                                  │    │
│  └───────────────┘       │ Charter · Architecture · Spikes  │    │
│                          │ Decisions · Delivery workflow     │    │
│                          └──────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────────┘
```

The `solution/` application contains exactly what participants produce during the timed labs. The `demo/` application is an advanced, pre-coded showcase and is not part of the 75-minute completion requirement.

## Hands-on incident-triage flow

```text
                        ┌───────────────────┐
                        │ Incident fixture  │
                        │ or REST request   │
                        └─────────┬─────────┘
                                  │
                                  ▼
┌───────────────────────────────────────────────────────────────────┐
│                        QUARKUS FLOW                               │
│                                                                   │
│  ┌─────────────┐    ┌─────────────────┐    ┌───────────────────┐ │
│  │ 1. Receive  │───▶│ 2. Deterministic│───▶│ 3. OpenAI        │ │
│  │ incident    │    │ triage          │    │ analysis          │ │
│  └─────────────┘    │                 │    │                   │ │
│                     │ • Validate      │    │ • Summary         │ │
│                     │ • Normalize     │    │ • Probable cause  │ │
│                     │ • Severity      │    │ • Confidence      │ │
│                     │ • Known pattern │    │ • Runbook         │ │
│                     └─────────────────┘    └─────────┬─────────┘ │
│                                                     │           │
│                                                     ▼           │
│                                           ┌───────────────────┐ │
│                                           │ Validate AI output│ │
│                                           └─────────┬─────────┘ │
│                                                     │           │
│                           ┌─────────────────────────┴─────────┐ │
│                           │                                   │ │
│                           ▼                                   ▼ │
│               ┌─────────────────────┐             ┌────────────┐│
│               │ Safe/high confidence│             │ High risk  ││
│               │ recommendation      │             │ or invalid ││
│               └──────────┬──────────┘             └─────┬──────┘│
│                          │                              │       │
│                          │                              ▼       │
│                          │                 ┌───────────────────┐│
│                          │                 │ 4. Request human  ││
│                          │                 │ approval          ││
│                          │                 └─────────┬─────────┘│
└──────────────────────────┼───────────────────────────┼──────────┘
                           │                           │
                           │                           ▼
                           │             ┌────────────────────────┐
                           │             │ Kafka CloudEvent       │
                           │             │ approval.requested     │
                           │             └────────────┬───────────┘
                           │                          │
                           │                          ▼
                           │             ┌────────────────────────┐
                           │             │ Human approver         │
                           │             │ Approve or reject      │
                           │             └────────────┬───────────┘
                           │                          │
                           │                          ▼
                           │             ┌────────────────────────┐
                           │             │ Kafka CloudEvent       │
                           │             │ approval.decided       │
                           │             │ + flowinstanceid       │
                           │             └────────────┬───────────┘
                           │                          │
                           │                          ▼
                           │             ┌────────────────────────┐
                           │             │ Quarkus Flow resumes   │
                           │             │ correct instance       │
                           │             └────────────┬───────────┘
                           │                          │
                           └──────────────┬───────────┘
                                          ▼
                              ┌────────────────────────┐
                              │ Final incident report  │
                              │                        │
                              │ • Triage decision      │
                              │ • AI recommendation    │
                              │ • Approval history     │
                              │ • Workflow status      │
                              └────────────────────────┘
```

The application keeps the business identifier (`incidentId`) separate from the engine routing identifier (`flowinstanceid`). The external approver must echo `flowinstanceid` on the callback so Quarkus Flow resumes the correct waiting instance.

## Runtime infrastructure

```text
                         External service
                    ┌──────────────────────┐
                    │     OpenAI API       │
                    └──────────▲───────────┘
                               │ HTTPS
                               │
┌──────────────────────────────┴─────────────────────────────────┐
│                       Quarkus application                      │
│                                                                │
│  REST API ──▶ Quarkus Flow ──▶ Java rules ──▶ OpenAI client   │
│                    │                                           │
│                    ├──────────────▶ Kafka                       │
│                    │                                           │
│                    └──────────────▶ PostgreSQL                  │
└────────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌────────────────────────────────────────────────────────────────┐
│                    Quarkus Dev Services                        │
│                    running through Podman                      │
│                                                                │
│         ┌─────────────────┐       ┌─────────────────┐          │
│         │ Kafka broker    │       │ PostgreSQL      │          │
│         │                 │       │                 │          │
│         │ Events and      │       │ Workflow state  │          │
│         │ correlation     │       │ and recovery    │          │
│         └─────────────────┘       └─────────────────┘          │
└────────────────────────────────────────────────────────────────┘
```

OpenAI is the only externally hosted runtime API required by the learning path. Kafka and PostgreSQL are provisioned automatically through Quarkus Dev Services using Podman.

## Full demo additions

```text
┌─────────────────────────────────────────────────────────────────┐
│                         demo/                                   │
│                                                                 │
│  ┌────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │ Keycloak   │  │ Resilience  │  │ Observability           │  │
│  │            │  │             │  │                         │  │
│  │ OIDC       │  │ Retry       │  │ OpenTelemetry           │  │
│  │ Roles      │  │ Timeout     │  │ Metrics                 │  │
│  │ Approvers  │  │ Fallback    │  │ Logs                    │  │
│  └────────────┘  │ Idempotency │  │ Grafana LGTM            │  │
│                  └─────────────┘  └─────────────────────────┘  │
│                                                                 │
│  ┌──────────────────────┐      ┌────────────────────────────┐  │
│  │ Richer AI workflow   │      │ Deployment                 │  │
│  │                      │      │                            │  │
│  │ Primary analyst      │      │ Container image            │  │
│  │ Recommendation check │      │ Kubernetes configuration   │  │
│  │ Manual fallback      │      │ Health/readiness           │  │
│  └──────────────────────┘      └────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

The demo is a reference implementation and presentation asset. It must not silently increase the prerequisites, scope, or duration of the hands-on solution.

## GitHub delivery flow

```text
Stage parent issue
        │
        ├── Implement stage ──▶ branch ──▶ PR ──▶ review ──▶ merge
        │
        └── Document + test ──▶ branch ──▶ PR ──▶ review ──▶ merge
                                                   │
                                                   ▼
                                      Validate stage time box
                                                   │
                                                   ▼
                                      Ask before next stage
```

Only one learning stage is active at a time. Each stage normally has two independently reviewable sub-issues: implementation, followed by documentation and clean-run validation.
