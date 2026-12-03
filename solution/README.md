# Hands-on solution

This directory contains the evolving application produced by the five hands-on labs.

Its scope is limited to the concepts required by the 75-minute path. Advanced showcase capabilities belong in [`demo/`](../demo/README.md), so they do not obscure the code that participants are expected to understand.

## Build baseline

The solution uses:

- OpenJDK 21 or newer, compiling to Java 21 bytecode;
- Maven 3.9.10 through the supplied wrapper;
- Quarkus 3.40.1.2;
- Quarkus Flow 1.4.0;
- Quarkus LangChain4j 1.15.1 with the OpenAI provider;
- Kafka supplied by Quarkus Dev Services; and
- PostgreSQL-backed Quarkus Flow persistence supplied by Dev Services.

Confirm the toolchain and build the current solution from this directory:

```bash
./mvnw --version
./mvnw verify
```

The Stage 3 solution uses `gpt-6-luna` through the OpenAI Responses API. A
live run reads `OPENAI_API_KEY` from the environment. Default tests use a CDI
alternative and a known fake test key, so `./mvnw verify` makes no provider
request and consumes no API credit. Request and response logging are disabled.

Stage 4 adds Kafka, and Stage 5 adds PostgreSQL persistence. Both services are
provisioned automatically through Podman-backed Quarkus Dev Services; no local
broker, database, connection URL, or credentials are required. The Stage 5
interactive walkthrough uses the `recovery` profile, whose deterministic AI
substitute keeps the restart exercise offline and free of model cost.
