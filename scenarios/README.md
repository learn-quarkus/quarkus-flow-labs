# Incident scenarios

This directory contains synthetic incident reports and supporting fixtures shared by the hands-on solution and the full demo.

Fixtures must be fictional, deterministic enough for automated tests, free of credentials and personal information, and small enough for readers to inspect directly.

## Stage 1 incident contract

Stage 1 uses [`incidents/checkout-latency.json`](incidents/checkout-latency.json) to introduce the smallest incident input needed to run a workflow:

- `incidentId` is the stable domain identifier for the fictional incident. It remains separate from the workflow engine's instance identifier.
- `service` names the affected fictional service.
- `summary` provides a short, human-readable description of the observed symptom.

These are the only fields in the Stage 1 contract. Severity, classification, logs, metrics, AI analysis, approval data, and workflow state are introduced only when a later approved stage needs them.
