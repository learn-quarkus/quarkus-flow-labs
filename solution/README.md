# Hands-on solution

This directory contains the evolving application produced by the five hands-on labs.

Its scope is limited to the concepts required by the 75-minute path. Advanced showcase capabilities belong in [`demo/`](../demo/README.md), so they do not obscure the code that participants are expected to understand.

## Build baseline

The solution uses:

- OpenJDK 21 or newer, compiling to Java 21 bytecode;
- Maven 3.9.10 through the supplied wrapper;
- Quarkus 3.40.1.2; and
- Quarkus Flow 1.4.0.

Confirm the toolchain and build the current solution from this directory:

```bash
./mvnw --version
./mvnw verify
```

The Stage 1 baseline uses only Quarkus Flow core and starts no container infrastructure.
