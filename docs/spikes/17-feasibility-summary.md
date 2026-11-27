# Technical feasibility summary and implementation handoff

GitHub parent: [#12](https://github.com/learn-quarkus/quarkus-flow-labs/issues/12)  
Consolidation issue: [#17](https://github.com/learn-quarkus/quarkus-flow-labs/issues/17)

## Executive conclusion

**Proceed with implementation.** The four high-risk capabilities required by the 75-minute hands-on path are supported on OpenJDK 21 with released Quarkus and Quarkus Flow artifacts and Podman-backed Dev Services.

The spikes validated:

- a Quarkus Flow Java DSL application and focused test;
- bounded OpenAI analysis with typed output and deterministic tests;
- Kafka and CloudEvent approval correlation across concurrent workflows; and
- PostgreSQL-backed workflow restoration after a Quarkus dev-mode force restart.

No major scope or architecture change is required before coding begins.

## Evidence

| Capability | Issue | Pull request | Result |
|---|---:|---:|---|
| Compatibility baseline | [#13](https://github.com/learn-quarkus/quarkus-flow-labs/issues/13) | [#19](https://github.com/learn-quarkus/quarkus-flow-labs/pull/19) | Supported |
| Structured OpenAI analysis | [#14](https://github.com/learn-quarkus/quarkus-flow-labs/issues/14) | [#20](https://github.com/learn-quarkus/quarkus-flow-labs/pull/20) | Supported |
| Kafka approval correlation | [#15](https://github.com/learn-quarkus/quarkus-flow-labs/issues/15) | [#18](https://github.com/learn-quarkus/quarkus-flow-labs/pull/18) | Supported |
| PostgreSQL recovery | [#16](https://github.com/learn-quarkus/quarkus-flow-labs/issues/16) | [#21](https://github.com/learn-quarkus/quarkus-flow-labs/pull/21) | Supported for the hands-on restart path |

Detailed evidence remains in the individual reports under `docs/spikes/` and their reproducible applications under `docs/spikes/13-compatibility-baseline/sample-app` and `spikes/`.

## Implementation baseline

Use this baseline for the first implementation PR:

| Component | Selected version or policy |
|---|---|
| Java | Vendor-neutral OpenJDK 21; compile release 21 |
| Maven wrapper | 3.9.10 |
| Quarkus platform | 3.40.1.2 |
| Quarkus Flow BOM | 1.4.0 |
| Quarkus LangChain4j | 1.15.1 where the OpenAI provider is introduced |
| Container runtime | Podman only |
| Infrastructure | Quarkus Dev Services in development and tests |

The compatibility, Kafka, and persistence spikes ran on Quarkus 3.40.1.2. The isolated OpenAI spike used Quarkus 3.40.1.1 because that is the platform micro version referenced by the Quarkus Flow 1.4.0 build. The hands-on solution must use the selected 3.40.1.2 baseline and rerun the OpenAI tests when stage 3 is integrated. This is a routine micro-version integration check, not an architecture change.

Use released artifacts only. Reconfirm supported micro versions immediately before publication, but do not change the Quarkus minor or major stream without a separate decision.

## Hands-on implementation recommendations

### Stage 1: First workflow

**Proceed.** Use the stable Quarkus Flow core and Java DSL demonstrated by #13.

- Supply the Maven wrapper and Java 21 enforcement.
- Keep the first workflow infrastructure-free.
- Include one focused `@QuarkusTest` and a simple inspectable output.
- Do not introduce the preview agentic compiler.

### Stage 2: Deterministic triage

**Proceed.** Keep deterministic policy in Java function tasks and workflow branches.

- Validate and normalize the incident before any model call.
- Match known symptoms and assign initial severity with explicit rules.
- Keep domain identifiers, including `incidentId`, independent of the workflow instance identifier.

The spike phase did not reveal a separate high-risk dependency for this stage.

### Stage 3: AI-assisted analysis

**Proceed with the stable function-task pattern.**

- Use a narrow Quarkus LangChain4j AI Service backed by OpenAI.
- Request typed output with strict JSON Schema.
- Apply application-level validation after mapping.
- Route invalid output or provider failure to manual review.
- Replace the AI Service in all default and CI tests.
- Keep the real OpenAI smoke test opt-in and outside normal verification.
- Never log or commit the API key or full model response.

The hands-on solution does not require the preview `quarkus-flow-langchain4j` agentic compiler. Any multi-agent use belongs to the optional demo and requires separate validation.

### Stage 4: Event-driven approval

**Proceed with Kafka supplied by Dev Services.**

Use the validated contract:

| Purpose | Value |
|---|---|
| Outbound event type | `org.acme.incident.approval.requested` |
| Callback event type | `org.acme.incident.approval.decided` |
| Workflow routing extension | `flowinstanceid` |
| Domain correlation field | `incidentId` |

- Preserve the engine-supplied `flowinstanceid` on the callback.
- Demonstrate two concurrent instances only in automated evidence, not as extra participant work.
- Treat startup `UNKNOWN_TOPIC_OR_PARTITION` warnings as recoverable when the broker subsequently becomes ready.
- Keep deduplication and richer delivery guarantees out of the timed lab.

### Stage 5: Durable execution

**Proceed with PostgreSQL supplied by Dev Services.**

- Add the Quarkus Flow JPA persistence extension.
- Enable automatic workflow restoration.
- Keep a stable Quarkus application name.
- Pause one workflow at its approval wait.
- Use the `s` key in the active Quarkus dev-mode session to force an application restart.
- Send the correlated approval after restart and verify completion.

Do not instruct readers to quit dev mode and launch a separate Maven process. Session-scoped Dev Services normally stop when the process exits, so that is not a zero-setup recovery demonstration. Full process or host restart belongs to the demo, where infrastructure lifecycle can be controlled explicitly.

## Confirmed limitations and responsibilities

- Podman must be installed, its machine must be running where applicable, and required images should be pulled during preflight. Initial image downloads are outside the 75-minute lab.
- OpenAI output remains probabilistic. Strict schema validation does not replace domain validation.
- Default and CI tests must never make a paid OpenAI call.
- Quarkus Flow correlation does not provide application-level deduplication or exactly-once semantics.
- Duplicate incident-start events require application or messaging-layer idempotency in a production-oriented design.
- PostgreSQL schema `update` is acceptable for disposable development evidence, not as the demo's production schema-management strategy.
- Quarkus Flow OpenTelemetry and the agentic compiler are preview capabilities and are not required by the hands-on path.

## Demo follow-up

The pre-coded demo may extend the validated hands-on solution with independently tracked work for:

- OIDC and Keycloak role-based approval;
- richer AI orchestration, including any preview multi-agent integration;
- idempotency, retries, timeouts, fallbacks, and error routing;
- complete logs, metrics, traces, and Grafana dashboards;
- controlled infrastructure lifecycle for full process recovery;
- schema migrations;
- container and Kubernetes deployment material; and
- broader integration and security tests.

These additions must not change the hands-on prerequisites, timing, or completed `solution/` code without an explicit scope decision.

## Implementation sequence

1. Define the synthetic incident contract and shared scenarios.
2. Scaffold `solution/` on the selected baseline with preflight checks.
3. Implement stages 1 through 5 sequentially, one sub-issue and pull request per stage.
4. Develop independent scenario, test, and lab-writing subtasks in parallel where file ownership does not overlap.
5. Validate the completed solution from a clean clone with OpenJDK 21 and Podman.
6. Tag the approved lab checkpoints.
7. Stabilize the hands-on contracts, then implement `demo/` capabilities in parallel sub-issues.

## Gate decision

The feasibility gate is **passed**. Implementation may begin after this report is reviewed and merged. Any new major product, editorial, architecture, dependency, scope, or workflow decision still requires explicit approval under the repository delivery workflow.
