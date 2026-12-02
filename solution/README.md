# Hands-on solution

This directory contains the evolving application produced by the five hands-on labs.

Its scope is limited to the concepts required by the 75-minute path. Advanced showcase capabilities belong in [`demo/`](../demo/README.md), so they do not obscure the code that participants are expected to understand.

## Build baseline

The solution uses:

- OpenJDK 21 or newer, compiling to Java 21 bytecode;
- Maven 3.9.10 through the supplied wrapper;
- Quarkus 3.40.1.2; and
- Quarkus Flow 1.4.0; and
- Quarkus LangChain4j 1.15.1 with the OpenAI provider.

Confirm the toolchain and build the current solution from this directory:

```bash
./mvnw --version
./mvnw verify
```

The Stage 3 solution uses `gpt-6-luna` through the OpenAI Responses API. A
live run reads `OPENAI_API_KEY` from the environment. Default tests use a CDI
alternative and a known fake test key, so `./mvnw verify` makes no provider
request and consumes no API credit. Request and response logging are disabled.

Stages 1 through 3 start no container infrastructure. Podman is not required
until a later stage explicitly introduces a Dev Service.
