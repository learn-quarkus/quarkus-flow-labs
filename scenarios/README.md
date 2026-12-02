# Incident scenarios

This directory contains synthetic incident reports and supporting fixtures shared by the hands-on solution and the full demo.

Fixtures must be fictional, deterministic enough for automated tests, free of credentials and personal information, and small enough for readers to inspect directly.

## Stage 1 incident contract

Stage 1 uses [`incidents/checkout-latency.json`](incidents/checkout-latency.json) to introduce the smallest incident input needed to run a workflow:

- `incidentId` is the stable domain identifier for the fictional incident. It remains separate from the workflow engine's instance identifier.
- `service` names the affected fictional service.
- `summary` provides a short, human-readable description of the observed symptom.

These are the only fields in the Stage 1 contract. Severity, classification, logs, metrics, AI analysis, approval data, and workflow state are introduced only when a later approved stage needs them.

## Stage 2 deterministic triage contract

Stage 2 keeps the three-field incident contract and adds deterministic outcomes to workflow state:

- `severity` is the result of ordered Java classification policy.
- `triageRoute` is selected by the Quarkus Flow branch for that severity.

Rules inspect the normalized `summary` case-insensitively. The first matching rule wins:

| Priority | Summary contains | `severity` | `triageRoute` |
|---:|---|---|---|
| 1 | `unavailable`, `failure`, or `failed` | `CRITICAL` | `IMMEDIATE_RESPONSE` |
| 2 | `slow` or `latency` | `HIGH` | `PRIORITY_REVIEW` |
| 3 | no known symptom | `MEDIUM` | `MANUAL_REVIEW` |

Critical keywords take precedence when a summary also contains a high-severity keyword. Matching is intentionally simple and transparent for the learning exercise; it does not interpret negation or replace production incident policy.

The fallback assigns `MEDIUM` so the workflow has three concise branches. Routing it to `MANUAL_REVIEW` makes clear that this is conservative tutorial policy rather than a confident production severity judgment.

### Expected fixture outcomes

| Fixture | Expected severity | Expected route |
|---|---|---|
| [`incidents/payment-failure.json`](incidents/payment-failure.json) | `CRITICAL` | `IMMEDIATE_RESPONSE` |
| [`incidents/checkout-latency.json`](incidents/checkout-latency.json) | `HIGH` | `PRIORITY_REVIEW` |
| [`incidents/inventory-mismatch.json`](incidents/inventory-mismatch.json) | `MEDIUM` | `MANUAL_REVIEW` |

Every `incidentId` remains a domain identifier independent of the workflow engine's instance identifier.

## Stage 3 AI-assisted analysis contract

Stage 3 preserves the complete deterministic triage state and adds advisory
analysis. The model cannot change `severity` or `triageRoute` and never returns
an executable remediation command.

The [`ai-analysis/`](ai-analysis/) fixtures isolate the probabilistic boundary
from deterministic tests:

| Fixture | Expected result | Reason |
|---|---|---|
| [`accepted-payment-analysis.json`](ai-analysis/accepted-payment-analysis.json) | `ACCEPTED` / `ANALYSIS_READY` | All schema and Java domain constraints pass |
| [`invalid-payment-analysis.json`](ai-analysis/invalid-payment-analysis.json) | `INVALID` / `MANUAL_ANALYSIS_REQUIRED` | The runbook identifier is not lowercase kebab-case |

Model refusal and provider failure have no response fixture because no
analysis is accepted. Deterministic substitutes represent them as
`UNAVAILABLE` with `MODEL_REFUSED` or `PROVIDER_ERROR`, and Quarkus Flow routes
both to `MANUAL_ANALYSIS_REQUIRED`.

The complete field, validation, state-transition, and ownership contract is
documented in the
[Stage 3 AI-assisted analysis contract](../docs/architecture/stage-3-ai-analysis-contract.md).
