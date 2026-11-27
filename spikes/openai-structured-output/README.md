# OpenAI structured-output spike

This disposable spike proves that a Quarkus Flow Java function task can invoke a typed Quarkus LangChain4j OpenAI AI Service, validate the mapped result, and return it as workflow output.

## Requirements

- Vendor-neutral OpenJDK 21
- An `OPENAI_API_KEY` only for the opt-in live smoke test

No container service is required by this isolated experiment.

## Deterministic test

The default suite replaces the generated AI Service with a CDI test alternative. It never calls OpenAI and uses no API credits.

```bash
./mvnw test
```

## Opt-in live smoke test

The live test is tagged `live-openai` and excluded by default. Run it explicitly only when an OpenAI API key is available:

```bash
export OPENAI_API_KEY=your-key
LIVE_OPENAI_API_KEY="$OPENAI_API_KEY" \
  ./mvnw \
  -Dtest=LiveOpenAiSmokeTest \
  -Dgroups=live-openai \
  -Dtest.excluded.groups= \
  test
```

The separate `LIVE_OPENAI_API_KEY` bridge keeps the default test profile on a known fake key even when a developer has `OPENAI_API_KEY` in the environment.

## Security

- The API key comes from the environment and is never committed.
- Request and response logging are disabled.
- Incident inputs are synthetic and sanitized.
- The model recommends a runbook identifier, never an executable command.
