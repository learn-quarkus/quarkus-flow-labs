# Simulations

This directory contains standalone interactive explainers for the learning path. Simulations illustrate the documented behavior; they do not replace the applications, tests, or validation commands under `solution/` and `labs/`.

## Stage 1 workflow simulator

Open [`stage-1-workflow-simulator/index.html`](stage-1-workflow-simulator/index.html) in a web browser. No build step, server, external service, or network connection is required.

The simulator mirrors the completed Stage 1 transition:

1. Start with `incidentId`, `service`, and `summary`.
2. Run the single `set` task.
3. Preserve the input and add `triageStatus: RECEIVED`.
