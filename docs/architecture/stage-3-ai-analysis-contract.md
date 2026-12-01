# Stage 3 AI-assisted analysis contract

## Purpose

Stage 3 enriches the completed deterministic triage state with bounded,
advisory AI analysis. The model does not classify severity, change the triage
route, approve an action, or execute remediation.

The workflow remains understandable when the model succeeds, refuses the
request, returns an invalid value, or cannot be reached. Quarkus Flow exposes
those outcomes as named tasks, state transitions, and branches rather than
hiding them inside one Java call.

## Input state

The AI boundary receives the completed Stage 2 `TriagedIncident` state:

| Field | Type | Owner | Meaning |
|---|---|---|---|
| `incidentId` | string | Incident contract | Stable domain identifier |
| `service` | string | Incident contract | Fictional affected service |
| `summary` | string | Incident contract | Normalized observed symptom |
| `severity` | enum | Java deterministic policy | `CRITICAL`, `HIGH`, or `MEDIUM` |
| `triageRoute` | enum | Quarkus Flow | `IMMEDIATE_RESPONSE`, `PRIORITY_REVIEW`, or `MANUAL_REVIEW` |

All five fields must survive every Stage 3 outcome unchanged. In particular,
AI risk and confidence never overwrite deterministic severity or routing.

Stage 3 analyzes every triaged incident. This keeps the participant journey
uniform and makes the AI boundary visible without adding another eligibility
branch to the 15-minute exercise.

## Advisory AI output

The provider is asked for exactly one `IncidentAnalysis` value:

| Field | Type | Constraint | Meaning |
|---|---|---|---|
| `analysisSummary` | string | Required and non-blank | Concise restatement of the analysis |
| `probableCause` | string | Required and non-blank | A hypothesis, not a confirmed diagnosis |
| `confidence` | number | Inclusive `0.0` through `1.0` | Model confidence in its analysis |
| `risk` | enum | `LOW`, `MEDIUM`, `HIGH`, or `CRITICAL` | Advisory AI risk assessment |
| `evidence` | array of strings | At least one non-blank item | Evidence grounded in the supplied incident |
| `recommendedRunbook` | string | Lowercase kebab-case | Identifier only, never a command or URL |

Strict JSON Schema constrains the provider response shape. Java then applies
the domain constraints in this table. Schema adherence does not prove that a
value is safe, grounded, or meaningful.

`ACCEPTED` means the value passed these structural and domain checks; it does
not mean the hypothesis is confirmed. Stage 3 does not introduce a confidence
threshold or route on the advisory `risk` value.

The accepted example is
[`accepted-payment-analysis.json`](../../scenarios/ai-analysis/accepted-payment-analysis.json).
The deliberately invalid example,
[`invalid-payment-analysis.json`](../../scenarios/ai-analysis/invalid-payment-analysis.json),
is structurally complete but violates the runbook-identifier policy.

## Outcome state

Stage 3 adds three fields to the preserved triage state:

| Field | Values | Rule |
|---|---|---|
| `analysisStatus` | `ACCEPTED`, `INVALID`, `UNAVAILABLE` | Describes the AI boundary result |
| `analysisDisposition` | `ANALYSIS_READY`, `MANUAL_ANALYSIS_REQUIRED` | Describes the Flow-selected path |
| `analysisReviewReason` | `null`, `DOMAIN_VALIDATION_FAILED`, `MODEL_REFUSED`, `PROVIDER_ERROR` | Stable, non-sensitive reason code |

An accepted outcome also contains `analysis` with the validated
`IncidentAnalysis`. Invalid or unavailable outcomes do not expose an analysis
as trusted workflow state.

| Provider/validation result | `analysisStatus` | `analysisDisposition` | `analysisReviewReason` |
|---|---|---|---|
| Candidate passes Java validation | `ACCEPTED` | `ANALYSIS_READY` | `null` |
| Candidate fails Java validation | `INVALID` | `MANUAL_ANALYSIS_REQUIRED` | `DOMAIN_VALIDATION_FAILED` |
| Model explicitly refuses | `UNAVAILABLE` | `MANUAL_ANALYSIS_REQUIRED` | `MODEL_REFUSED` |
| Authentication, rate-limit, timeout, network, or provider failure | `UNAVAILABLE` | `MANUAL_ANALYSIS_REQUIRED` | `PROVIDER_ERROR` |

The reason is a controlled code. Provider exception messages, prompts, API
keys, and full raw responses must not be copied into workflow state or logs.
Stage 3 does not retry: retries, timeouts, and circuit breakers are outside the
timed hands-on scope.

## Visible Flow contract

```text
TriagedIncident
      |
      v
requestAiAnalysis       Java calls the provider and normalizes failure
      |
      v
validateAiAnalysis      Java applies deterministic domain validation
      |
      v
routeByAnalysisStatus   Flow switch
      | accepted                 | invalid or unavailable
      v                          v
analysisReady            manualAnalysisReview
      |                          |
      +------------+-------------+
                   v
          completed Stage 3 state
```

The named tasks are part of the learning contract:

- `requestAiAnalysis` is the explicit provider boundary.
- `validateAiAnalysis` is a separate function task so validation remains
  observable rather than being buried in provider mapping.
- `routeByAnalysisStatus` is a Flow switch, not a Java `if` that hides the
  accepted and fallback paths.
- `analysisReady` and `manualAnalysisReview` set the final analysis
  disposition without changing `severity` or `triageRoute`.

## Responsibility boundary

Java owns:

- the typed AI Service and bounded prompt;
- provider invocation and safe failure translation;
- structured mapping and deterministic domain validation; and
- controlled status and reason values supplied to the workflow.

Quarkus Flow owns:

- when provider invocation and validation happen;
- the visible order of named tasks;
- the switch on analysis status;
- the accepted and manual-analysis state transitions; and
- the completed workflow state.

The OpenAI-backed path requires an API key and network access. Default and CI
tests use a deterministic CDI substitute and never make a paid or network
call. The same tests must exercise accepted, invalid, refused, and provider
failure behavior.

## Scope boundary

Stage 3 does not add Kafka, CloudEvents, human approval, persistence, recovery,
multi-agent behavior, provider portability, or the preview Quarkus Flow
agentic compiler. It establishes only the hands-on analysis contract needed by
later, separately approved work.
