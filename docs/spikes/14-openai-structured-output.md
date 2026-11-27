# Spike #14: Structured OpenAI incident analysis

## Question

Can Quarkus Flow invoke an OpenAI-backed Quarkus LangChain4j service and consume validated structured incident-analysis output while automated tests use a deterministic substitute?

## Conclusion

**Supported.** A stable Quarkus Flow Java function task can call a typed Quarkus LangChain4j OpenAI AI Service. The workflow receives the typed result, application validation can reject incomplete or unsafe output, deterministic tests can replace the generated AI Service without making a network call, and an opt-in live smoke test completed successfully against OpenAI.

The hands-on path does not need the preview `quarkus-flow-langchain4j` agentic compiler for this single bounded task. It uses the stable `quarkus-flow` core plus Quarkus LangChain4j's OpenAI provider.

## Released dependency baseline

| Component | Version | Evidence |
|---|---:|---|
| Quarkus | `3.40.1.1` | Version used by the Quarkus Flow 1.4.0 parent POM |
| Quarkus Flow | `1.4.0` | Released BOM and core extension |
| Quarkus LangChain4j | `1.15.1` | Version used by the Quarkus Flow 1.4.0 parent POM |
| OpenJDK | `21.0.7` | Vendor-neutral OpenJDK runtime used for the successful tests |
| Maven | `3.9.10` | Version pinned by the generated Maven wrapper |

Quarkus Flow 1.4.0 itself compiles for Java 17, but the spike compiles and runs at the project-approved OpenJDK 21 level.

## Experiment

The spike under `spikes/openai-structured-output/` contains:

- an `IncidentAiService` declared with `@RegisterAiService`;
- a typed `IncidentAnalysis` response containing summary, probable cause, confidence, risk, evidence, and recommended runbook;
- OpenAI Responses API configuration with strict JSON Schema output;
- an `IncidentAnalysisService` that validates mapped output before returning it;
- an `IncidentAnalysisFlow` that invokes the service through a named Flow Java function task;
- deterministic workflow tests using a CDI test alternative; and
- an opt-in live OpenAI smoke test excluded from normal test runs.

The configuration keeps `OPENAI_API_KEY` outside the repository and disables model request and response logging.

## Commands and results

Deterministic OpenJDK 21 suite:

```bash
env JAVA_HOME=/path/to/openjdk-21 ./mvnw test
```

Result:

```text
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Opt-in live OpenAI smoke test:

```bash
env JAVA_HOME=/path/to/openjdk-21 \
  LIVE_OPENAI_API_KEY="$OPENAI_API_KEY" \
  ./mvnw \
  -Dtest=LiveOpenAiSmokeTest \
  -Dgroups=live-openai \
  -Dtest.excluded.groups= \
  test
```

Result:

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The successful live output was mapped to the requested Java record and passed the application validator. No key or full response body is recorded in this report.

## Validation findings

Strict JSON Schema guarantees the response shape, but it does not eliminate domain validation. During the live experiment, the first response was structurally valid but its runbook value did not satisfy the required lowercase kebab-case policy. The post-mapping validator rejected it. After the prompt stated the exact runbook constraint, a second live response passed.

The application must therefore continue to validate:

- required non-blank text;
- confidence in the inclusive `0.0` to `1.0` range;
- a recognized risk value;
- at least one non-blank evidence item; and
- a safe runbook identifier format.

Validation failure should route the eventual workflow to manual review rather than retrying indefinitely or treating malformed output as an operational recommendation.

## Test isolation

The normal test profile uses a known fake key and replaces `IncidentAiService` with a CDI test alternative. Having `OPENAI_API_KEY` in a developer environment does not cause the default test suite to call OpenAI. The live test requires an explicit test tag and a separate `LIVE_OPENAI_API_KEY` bridge.

## Maturity and limitations

- The Quarkus Flow core and Java function task used here are stable.
- The `quarkus-flow-langchain4j` extension is preview, but it is not required for this design. It is only needed if the demo adopts LangChain4j agentic annotations or generated multi-agent workflows.
- Typed model output is still probabilistic in content. JSON Schema plus application validation is mandatory.
- The OpenAI integration is synchronous from the Java function's perspective; workflow-level timeout, retry, and fallback behavior belongs in later resilience work.
- The live test incurs an API call and remains opt-in. CI must run only the deterministic suite.
- Quarkus emitted non-fatal build warnings about optional OpenTelemetry span types not present in this minimal spike. They did not affect compilation, startup, workflow execution, or tests.

## Recommendation

Proceed with stage 3 using this pattern:

1. Keep the AI task narrow and typed.
2. Call it through a stable Flow Java function task.
3. Use strict JSON Schema output and an application validator.
4. Route validation failure or provider failure to human review.
5. Mock the AI Service in all default and CI tests.
6. Keep any later multi-agent use in the optional demo and treat the preview integration as a separate decision.
