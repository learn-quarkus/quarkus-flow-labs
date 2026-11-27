# Contributing

Thank you for helping build the Quarkus Flow learning path and demonstration application.

This project tracks ideation, decisions, technical spikes, implementation, documentation, and publication work in GitHub. Read the [delivery workflow](docs/delivery-workflow.md) before starting a change.

## Find ready work

Choose an open GitHub sub-issue that:

- belongs to an active milestone;
- has explicit scope and acceptance criteria;
- describes the required validation;
- has no unresolved major decision; and
- is not already assigned or linked to an active branch or pull request.

If the proposed work has no issue, create one using the appropriate task, decision, or spike template. Independently reviewable work must be represented by a native GitHub sub-issue rather than only a checklist item.

## Decisions

Do not silently introduce major product, editorial, architecture, dependency, scope, or workflow decisions.

When a major decision is unresolved:

1. Stop the affected implementation.
2. Open or update a decision issue.
3. Document the context, viable options, tradeoffs, and recommendation.
4. Obtain explicit approval.
5. Link the approval record from the issue and pull request.

Routine implementation choices may be made within an approved sub-issue when they do not change its outcome or constraints.

## Create a branch

Start from an up-to-date `main` branch and create one branch per sub-issue. Codex-created branches use:

```text
codex/<issue-number>-<short-description>
```

Keep changes within the linked sub-issue. Avoid unrelated cleanup or formatting.

## Implement and validate

Follow the validation requirements in the issue. At minimum:

- documentation changes must be checked for formatting, links, terminology, and executable examples;
- configuration changes must be parsed or loaded by a representative tool;
- code changes must include focused tests and the relevant build or integration test;
- technical spikes must capture exact versions, commands, observations, and conclusions; and
- learning-lab changes must be exercised using only the documented prerequisites.

Never commit credentials, API keys, tokens, private incident data, personal information, or generated secrets. All incident fixtures must be fictional.

## Open a pull request

Open one pull request for one primary sub-issue and complete the pull request template. Include:

```text
Closes #<sub-issue-number>
```

Record validation commands and relevant results. Link related issues without a closing keyword. If review reveals independent follow-up work, create an issue instead of leaving it only in a review comment.

## Documentation contributions

Documentation-only changes follow the same issue, branch, validation, and pull request process as code. Place material according to the [repository structure](docs/repository-structure.md):

- learning instructions under `labs/`;
- completed hands-on code under `solution/`;
- advanced showcase material under `demo/`;
- synthetic data under `scenarios/`; and
- decisions, architecture, ideation, and spike findings under `docs/`.

## After merge

Confirm that the primary sub-issue closed and its parent progress updated. Start dependent work only after updating the local `main` branch with the merged change.
