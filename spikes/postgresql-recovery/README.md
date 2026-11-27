# PostgreSQL recovery spike

This disposable application tests whether a Quarkus Flow workflow can wait for
an external event, survive an application restart, and complete after its
correlated response arrives. PostgreSQL and Kafka are supplied automatically by
Quarkus Dev Services through Podman.

The experiment, exact commands, evidence, and lifecycle limitations are in
[`docs/spikes/16-postgresql-recovery.md`](../../docs/spikes/16-postgresql-recovery.md).
