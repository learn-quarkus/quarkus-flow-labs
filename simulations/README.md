# Simulations

This directory contains standalone interactive explainers for the learning path. Simulations illustrate the documented behavior; they do not replace the applications, tests, or validation commands under `solution/` and `labs/`.

## Stage 1 workflow simulator

Open [`stage-1-workflow-simulator/index.html`](stage-1-workflow-simulator/index.html) in a web browser. No build step, server, external service, or network connection is required.

The simulator mirrors the completed Stage 1 transition:

1. Start with `incidentId`, `service`, and `summary`.
2. Run the single `set` task.
3. Preserve the input and add `triageStatus: RECEIVED`.

## Stage 2 triage simulator

Open [`stage-2-triage-simulator/index.html`](stage-2-triage-simulator/index.html) in a web browser. No build step, server, external service, network connection, or container is required.

The simulator mirrors the completed Stage 2 workflow:

1. Choose a committed incident fixture or edit a custom summary.
2. Run the named `classifyIncident` Flow function task and inspect the ordered Java rules.
3. Follow the `routeBySeverity` Flow switch into the selected named route task.
4. Inspect the completed state containing `severity` and `triageRoute`.

The critical, high, fallback, and mixed-keyword scenarios demonstrate all three routes and first-match precedence.
