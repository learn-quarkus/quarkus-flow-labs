# Quarkus Flow Labs

An incremental learning path for building AI-assisted, event-driven, and durable workflows with Quarkus Flow.

Project planning, decisions, spikes, implementation, and publication work are tracked in GitHub Issues and pull requests.

The completed hands-on guides are published at
[learn-quarkus.github.io/quarkus-flow-labs](https://learn-quarkus.github.io/quarkus-flow-labs/).

## Repository areas

- [`labs/`](labs/README.md) contains the 75-minute hands-on learning path.
- [`solution/`](solution/README.md) contains the completed hands-on application.
- [`demo/`](demo/README.md) contains the full pre-coded showcase.
- [`scenarios/`](scenarios/README.md) contains synthetic incident data shared by the solution and demo.
- [`docs/`](docs/repository-structure.md) contains project decisions, architecture, spike reports, and delivery documentation.

## Preview the lab documentation

Install the pinned documentation dependency, then run the same strict build
used by GitHub Actions:

```bash
python -m pip install --requirement docs-site/requirements.txt
scripts/build-docs-site.sh
mkdocs serve
```

The build intentionally copies only the completed lab guides into the Pages
source tree. Application code and other repository content are not included in
the deployed artifact.
