# Spike: PostgreSQL workflow recovery with Dev Services

Issue: [#16](https://github.com/learn-quarkus/quarkus-flow-labs/issues/16)

## Question and boundaries

Can Quarkus Flow persist a workflow that is paused for an external approval in
PostgreSQL supplied by Quarkus Dev Services on Podman, restore it after an
application restart, and complete it when the correlated response arrives?

This spike intentionally does not design the final lab, promote its code into
`solution/`, configure manually managed infrastructure, or validate a
production deployment.

## Conclusion

**Supported for the hands-on path.** The paused workflow was persisted in the
PostgreSQL Dev Service. A Quarkus dev-mode force restart restored the workflow
at its event wait. A response carrying the workflow instance ID then resumed
the restored workflow and produced the expected persisted decision.

No manually managed database or broker was required. For the hands-on lab, use
the dev-mode force restart described below rather than exiting and starting a
new dev-mode process.

## Tested baseline

| Component | Tested value |
| --- | --- |
| OpenJDK | 21.0.7 |
| Maven Wrapper | 3.9.10 |
| Quarkus platform | 3.40.1.2 |
| Quarkus Flow | 1.4.0 |
| Container runtime | Podman (Testcontainers reported server 5.3.2) |
| PostgreSQL Dev Service image | `docker.io/library/postgres:18` |
| Kafka Dev Service image | `docker.io/apache/kafka-native:4.2.0` |

The experiment ran on macOS/aarch64. The project compiles with Java release 21.
The final interactive run set `TESTCONTAINERS_REUSE_ENABLE=false`, so its
successful in-session restart did not depend on reusable-container support.

## Smallest useful experiment

The spike workflow has three tasks:

1. emit an approval-requested event;
2. wait for an approval-decided event whose `flowinstanceid` CloudEvent
   extension matches the running workflow instance; and
3. persist the resulting decision through Hibernate ORM.

The REST resource starts the workflow, publishes the correlated response, and
reads the final decision. The final decision table is not required for Flow
recovery; it makes successful post-restart completion independently observable.

## Dependencies and configuration

The experiment uses these application dependencies:

```xml
<dependency>
    <groupId>io.quarkiverse.flow</groupId>
    <artifactId>quarkus-flow</artifactId>
    <version>1.4.0</version>
</dependency>
<dependency>
    <groupId>io.quarkiverse.flow</groupId>
    <artifactId>quarkus-flow-jpa</artifactId>
    <version>1.4.0</version>
</dependency>
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-jdbc-postgresql</artifactId>
</dependency>
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-hibernate-orm</artifactId>
</dependency>
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-messaging-kafka</artifactId>
</dependency>
```

There is no datasource URL, username, password, or Kafka bootstrap-server
configuration. Those omissions activate Dev Services. The relevant settings
are:

```properties
quarkus.application.name=postgresql-recovery-spike
quarkus.datasource.db-kind=postgresql
quarkus.hibernate-orm.schema-management.strategy=update
quarkus.flow.persistence.auto-restore=true
quarkus.flow.messaging.devservices-messaging-enabled=true

mp.messaging.outgoing.flow-in-outgoing.connector=smallrye-kafka
mp.messaging.outgoing.flow-in-outgoing.topic=flow-in
mp.messaging.outgoing.flow-in-outgoing.value.serializer=org.apache.kafka.common.serialization.StringSerializer
mp.messaging.outgoing.flow-in-outgoing.key.serializer=org.apache.kafka.common.serialization.StringSerializer
```

`quarkus.application.name` remains stable across the restart because Flow uses
the application identity when restoring persisted instances.

## Reproduction

From `spikes/postgresql-recovery`, select an OpenJDK 21 installation and run the
focused test:

```bash
export JAVA_HOME=/path/to/openjdk-21
./mvnw test
```

Start the application:

```bash
./mvnw quarkus:dev
```

In a second terminal, start an incident and retain the returned `instanceId`:

```bash
curl --fail-with-body \
  --header 'Content-Type: application/json' \
  --data '{"incidentId":"INC-RESTORE","summary":"Checkout latency is high"}' \
  http://localhost:8080/spike/incidents
```

In the dev-mode terminal, press `s`. Quarkus reports a forced restart. This
restarts the application inside the same dev-mode session while leaving its Dev
Services running. After the application is ready again, publish a decision,
replacing the example instance ID with the value returned above:

```bash
curl --fail-with-body \
  --request POST \
  --header 'Content-Type: application/json' \
  --data '{"incidentId":"INC-RESTORE","approved":true,"reviewer":"alice"}' \
  http://localhost:8080/spike/approvals/WORKFLOW_INSTANCE_ID

curl --fail-with-body \
  http://localhost:8080/spike/decisions/INC-RESTORE
```

## Evidence

The focused automated test completed with:

```text
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

During the final manual restart experiment, reusable-container support was
explicitly disabled:

```bash
TESTCONTAINERS_REUSE_ENABLE=false ./mvnw quarkus:dev
```

The observed results were:

- the start request returned workflow instance
  `01M8E0SD4PVD9KT9XFEMH8QG7J` for incident `INC-NOREUSE`;
- logs showed `waitForApproval` before the restart;
- after `s`, logs showed the same task starting as Flow restored the persisted
  workflow during application startup;
- the post-restart correlated response returned HTTP `202`; and
- the final read returned:

```json
{"incidentId":"INC-NOREUSE","status":"APPROVED","reviewer":"alice"}
```

These observations establish both sides of the experiment: the wait survived
the application restart, and the restored instance consumed the correlation
event and completed.

## Dev Services lifecycle limitations

- A dev-mode force restart (`s`) preserves the Dev Services within the active
  dev-mode session. It is the zero-setup recovery demonstration suitable for
  the timed lab.
- Exiting dev mode with `q` ends that Dev Services session and normally stops
  its containers. Therefore, quitting and launching a completely new Maven
  process is not the same experiment.
- Reuse across separate processes requires Testcontainers reusable-container
  configuration outside the project and can leave containers running. That is
  inappropriate as a required hands-on prerequisite.
- Test-mode Dev Services are scoped to the test run. The automated test checks
  that a workflow reaches the durable wait, while the interactive sequence
  validates the restart boundary.
- Schema `update` is appropriate for this disposable dev/test experiment. A
  longer-lived demo should manage schema evolution explicitly rather than rely
  on automatic updates.

## Recommendation

Proceed with PostgreSQL persistence in the durable-execution stage. Provide the
application code and use one dev-mode force restart so learners can observe
recovery without installing or configuring PostgreSQL. Keep full process or
host restarts in the pre-coded demo, where the database lifecycle can be
controlled explicitly.

## References

- [Quarkus Flow persistence](https://docs.quarkiverse.io/quarkus-flow/dev/persistence.html)
- [Quarkus Flow initialization and auto-restore](https://docs.quarkiverse.io/quarkus-flow/dev/reference-initialization.html)
- [Quarkus Dev Services for databases](https://quarkus.io/version/3.40/guides/databases-dev-services/)
