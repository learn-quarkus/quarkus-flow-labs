# Delivery workflow

This repository uses GitHub Issues, native sub-issues, milestones, branches, and pull requests as the system of record for all project work.

## Work hierarchy

The hierarchy has three levels:

1. A milestone groups work toward a project gate or learning-path stage.
2. A parent issue describes a meaningful outcome and its completion criteria.
3. A sub-issue describes one independently reviewable deliverable.

Parent issues track outcomes. Sub-issues track the work that produces those outcomes. A parent issue normally remains open until all required sub-issues are complete and its own completion criteria have been verified.

## Sub-issue or checklist item

Create a sub-issue when the work:

- produces an independently reviewable artifact;
- needs its own branch or pull request;
- can be assigned, prioritized, or blocked independently;
- requires separate validation evidence; or
- records a decision or technical investigation that must remain discoverable.

Use a checklist inside an issue when the steps are small, inseparable parts of one deliverable and do not need independent review.

Do not hide follow-up work in pull request comments. Create or link an issue so that the work remains visible after the pull request is merged.

## Issue readiness

A sub-issue is ready for implementation when it has:

- a parent issue;
- enough context to understand why the work matters;
- explicit scope and exclusions;
- observable acceptance criteria;
- an appropriate validation method; and
- no unresolved major decision.

Major product, editorial, architecture, dependency, scope, or workflow decisions require explicit approval before implementation. Routine implementation details may be resolved during the work when they do not change an approved outcome.

## Branches

Create one branch from an up-to-date `main` branch for each sub-issue.

Branches created by Codex use:

```text
codex/<issue-number>-<short-description>
```

For example:

```text
codex/18-openai-structured-output
```

Keep a branch limited to its linked sub-issue. If new work is independently reviewable, create another sub-issue and branch.

## Commits

Commits should:

- describe the result in imperative language;
- contain no credentials, tokens, private data, or generated secrets;
- avoid unrelated formatting or cleanup; and
- leave the branch in a reviewable state.

Several commits are acceptable when they help review the change. Pull request history may be squash-merged when the individual commits do not need to be preserved.

## Pull requests

Open one pull request for one primary sub-issue. Include the following closing reference in the pull request description:

```text
Closes #<sub-issue-number>
```

Use non-closing links for related issues. A pull request may close more than one issue only when separating them would create artificial or non-functional changes, and the exception must be explained in the pull request.

Every pull request must describe:

- the outcome and reason for the change;
- its primary sub-issue;
- the changes made;
- validation commands and relevant results;
- decisions or assumptions introduced by the change; and
- effects on the reader experience or learning path.

Draft pull requests are appropriate for early feedback, but they do not make an issue complete.

## Validation

Validation must be proportional to the change:

- Documentation: formatting, links, examples, terminology, and consistency checks.
- Configuration: syntax validation and a representative load or execution check.
- Code: focused automated tests plus the relevant build or integration test.
- Technical spikes: captured commands, versions, observations, and an explicit conclusion.
- Learning labs: a clean-environment walkthrough using only documented prerequisites.

If a check cannot be run, state why and create a follow-up issue when the gap affects completion criteria.

## Review and merge

A pull request is ready to merge when:

- its linked sub-issue acceptance criteria are satisfied;
- required validation has passed;
- major decisions have an explicit approval record;
- review comments are resolved or tracked as issues; and
- the branch is current enough to merge safely.

Merging the pull request closes its primary sub-issue through the closing reference. The parent issue progress then updates through GitHub's native sub-issue relationship.

After a merge, update the local `main` branch before starting the next dependent sub-issue.

## Technical spikes

A spike reduces a stated uncertainty; it is not tutorial implementation by default. Spike pull requests must record:

- the question and boundaries;
- the smallest useful experiment;
- exact versions and environment assumptions;
- reproducible evidence;
- supported, unsupported, or inconclusive results; and
- recommended follow-up work.

Spike code is disposable unless a later approved sub-issue explicitly promotes it into a lab.

## Decision handling

When work reveals a major unresolved decision:

1. Stop the affected implementation work.
2. Create or update a decision issue with context and viable options.
3. Record a recommendation without treating it as approved.
4. Request explicit approval.
5. Link the approval record in the decision issue and affected pull request.
6. Resume implementation using the approved direction.

This preserves the reasoning behind the learning path and prevents significant choices from being buried in code or review conversation.
