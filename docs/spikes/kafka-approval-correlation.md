# Kafka approval event correlation spike

Status: **Supported**

GitHub issue: [#15](https://github.com/learn-quarkus/quarkus-flow-labs/issues/15)

## Question

Can a Quarkus Flow instance publish an approval request, wait, correlate a CloudEvent response, and resume through Kafka supplied by Quarkus Dev Services on Podman? Can two concurrent instances receive opposite decisions without cross-instance leakage?

## Environment

| Component | Validated version |
|---|---|
| OpenJDK | 21.0.7 |
| Maven | 3.9.10 |
| Quarkus | 3.40.1.2 |
| Quarkus Flow | 1.4.0 |
| Podman client | 5.8.2 |
| Podman server | 5.3.2 |
| Host | macOS arm64 |

Only released Maven artifacts were used.

## Experiment

The isolated application under `spikes/kafka-correlation/` defines this workflow:

1. Emit `org.acme.incident.approval.requested` with the incident request.
2. Wait for `org.acme.incident.approval.decided`.
3. Filter the callback with `extensionByInstanceId("flowinstanceid")`.
4. Convert the decision into an `APPROVED` or `REJECTED` result.

The test:

1. Subscribes to the real Kafka-backed `flow-out` topic.
2. Starts `INC-001` and `INC-002` concurrently.
3. Reads the engine-supplied `flowinstanceid` from each outbound CloudEvent.
4. Sends the `INC-002` approval callback first.
5. Sends the `INC-001` rejection callback second.
6. Asserts that each future completes with its own incident ID, reviewer, and decision.

The callbacks intentionally arrive in the opposite order from workflow creation. This proves that event type alone does not choose the instance and that the `flowinstanceid` extension isolates the two waits.

## Configuration

The application enables the Quarkus Flow development shortcut:

```properties
quarkus.flow.messaging.devservices-messaging-enabled=true
```

With `quarkus-messaging-kafka` on the classpath, this configures the default `flow-in`, `flow-out`, and lifecycle channels and causes Kafka Dev Services to provision an ephemeral broker through Podman.

Two extra test channels connect to the same topics:

- `flow-out-incoming` observes approval requests emitted by the workflow.
- `flow-in-outgoing` publishes approval callbacks to the engine.

Production configuration must explicitly map the engine channels to a real broker; the development shortcut applies only in dev and test modes.

## Command

The test was executed with OpenJDK 21 explicitly selected:

```shell
JAVA_HOME=/path/to/openjdk-21 mvn test
```

## Evidence

The first complete run produced:

```text
Dev Services for Kafka started
kafka-correlation-spike ... powered by Quarkus 3.40.1.2
Workflow ... INC-002 ... status=APPROVED
Workflow ... INC-001 ... status=REJECTED
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

The test runs through Kafka provisioned by Dev Services; it does not replace Kafka with the SmallRye in-memory connector.
Dev Services selected the default `docker.io/apache/kafka-native:4.2.0` image and started it through the Podman server. A second clean test execution also completed successfully with the same two-instance isolation assertions.

## Findings

- Quarkus Flow 1.4.0 supports the intended callback pattern on Quarkus 3.40.1.2.
- `emitJson` automatically attaches `flowinstanceid` to the outbound CloudEvent.
- The external approver must preserve that value and echo it as a CloudEvent extension on the callback.
- `extensionByInstanceId("flowinstanceid")` routes the callback to the matching waiting workflow instance.
- Opposite decisions delivered in reverse order remain isolated between two concurrent instances.
- The application should keep its stable business key (`incidentId`) in addition to the engine instance ID. The former is the domain identifier; the latter is the workflow routing key.
- Kafka topic creation can briefly produce recoverable `UNKNOWN_TOPIC_OR_PARTITION` warnings during startup; the broker and consumers recover without configuration changes.

## Limitations and responsibilities

- Quarkus Flow does not provide server-side event deduplication or exactly-once execution. A production consumer must make callback handling idempotent.
- A duplicate start event creates another workflow instance unless the application or messaging layer deduplicates it.
- This spike validates live-process pause and resume. Persistence and recovery across application restarts belong to issue #16.
- The Dev Services broker is ephemeral and is not production configuration.
- The Podman machine and required container images must be available before the timed lab. Initial image download time is outside the 75-minute learning path.

## Recommendation

Proceed with Kafka-backed human approval in Lab 4.

Use the same contract demonstrated here:

- outbound type: `org.acme.incident.approval.requested`;
- callback type: `org.acme.incident.approval.decided`;
- workflow routing extension: `flowinstanceid`; and
- domain correlation field: `incidentId`.

Keep the hands-on explanation focused on capturing and echoing `flowinstanceid`. Move deduplication and richer delivery guarantees into the full demo or optional production guidance.
