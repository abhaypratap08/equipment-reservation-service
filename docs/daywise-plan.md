# Day-wise delivery and commit plan

Use one commit per completed checkpoint. Commit only after reviewing the diff and running the checks listed for that day. The commit messages below are templates; do not create commits for work that has not actually been completed. The calendar date of each commit should be the real date on which the work is done.

| Internship day | Scope | Expected files / evidence | Suggested commit |
|---|---|---|---|
| Day 1 | Understand brief, preserve starter kit, domain model, use cases, architecture, setup baseline | `docs/`, `resources/starter-kit/`, README | `docs: define reservation domain and project requirements` |
| Day 2 | Implement domain types, invariants, validation and repository abstraction | domain classes, repository interface, unit tests | `feat: add validated reservation domain model` |
| Day 3 | Implement reserve, cancel, availability, H2 persistence and seed | service, JDBC repository, schema/seed, CLI | `feat: implement reservation workflows with H2 persistence` |
| Day 4 | Boundary, quantity, cancellation, unknown-item and restart tests | automated tests, test report/evidence | `test: cover reservation boundaries and persistence` |
| Day 5 | Refactor responsibilities, logging, exceptions, atomicity/concurrency limits | revised service, exception mapping, ADR/release notes | `refactor: harden reservation flow and error handling` |
| Day 6 | Reset workflow, demo examples, clean-clone instructions, final evidence | README, demo transcript, evidence log, file index | `docs: complete reproducible project handover` |

## Commit procedure

For each completed day:

```bash
git status --short
git diff --check
git diff --stat
git add <only-the-files-for-this-checkpoint>
git diff --cached --check
git diff --cached
git commit -m "<suggested message>"
```

After each commit:

```bash
git log --oneline --decorate -6
git status --short
```

Do not use `--allow-empty`, fabricated author dates, or backdated commits to make the history look longer. If multiple checkpoints are completed on the same calendar day, separate commits are still acceptable, but their dates will naturally be the same.
