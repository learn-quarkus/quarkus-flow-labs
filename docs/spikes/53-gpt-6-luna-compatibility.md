# Stage 3 GPT-6 Luna compatibility evidence

GitHub issue: [#53](https://github.com/learn-quarkus/quarkus-flow-labs/issues/53)

## Question

Can the Stage 3 solution use `gpt-6-luna` through Quarkus LangChain4j 1.15.1,
the OpenAI Responses API, and strict structured output on the approved Quarkus
3.40.1.2 and Quarkus Flow 1.4.0 baseline?

## Result

**Supported with explicit domain instructions and post-mapping validation.**

The model returned output that mapped to the typed Java record through strict
JSON Schema. The first bounded call mapped successfully but Java validation
rejected a blank `probableCause`. After the prompt explicitly required every
field to be populated and the text/evidence fields to be non-blank, the second
bounded call mapped and passed all Java domain checks.

No API key, prompt payload, or full model response is captured in this report.

## Baseline

| Component | Version or setting |
|---|---|
| Runtime used | Eclipse Temurin OpenJDK 25.0.4.1 |
| Compilation target | Java 21 |
| Maven wrapper | 3.9.10 |
| Quarkus | 3.40.1.2 |
| Quarkus Flow | 1.4.0 |
| Quarkus LangChain4j | 1.15.1 |
| Provider/model | OpenAI `gpt-6-luna` |
| API mode | Responses API |
| Response format | Strict JSON Schema |

## Deterministic verification

Default tests replace the generated AI Service with a CDI alternative. The
test configuration supplies a known fake key even when `OPENAI_API_KEY` is set
in the developer environment.

```bash
./mvnw -B \
  -Dtest=IncidentAnalysisValidatorTest,DeterministicIncidentAiServiceTest,IncidentWorkflowAnalysisTest,IncidentWorkflowTest \
  test
```

Result:

```text
Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The deterministic workflow evidence covers accepted, domain-invalid, model
refusal, and provider-failure outcomes. Every outcome preserves the Stage 2
severity and triage route.

## Opt-in live verification

The live test is tagged `live-openai`, excluded by default, and enabled only
when `LIVE_OPENAI_API_KEY` is present:

```bash
LIVE_OPENAI_API_KEY="$OPENAI_API_KEY" \
./mvnw -B \
  -Dtest=LiveOpenAiModelSmokeTest \
  -Dgroups=live-openai \
  -Dtest.excluded.groups= \
  test
```

Final result after tightening the prompt:

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Conclusion

Proceed with `gpt-6-luna` for Stage 3. Keep strict schema mapping, the explicit
non-blank prompt constraints, and Java validation together. Do not weaken the
validator merely because a response maps to the requested record. Default and
CI verification must remain offline, and the live call remains optional and
paid.
