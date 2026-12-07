# Java & Enterprise Software student starter kit

This kit fills the practical setup and starter-file gaps in the Classroom project. Read it with assignment 00 and the editable student workbook. It contains learning inputs and blank templates, not a finished submission.

## Start in 30 to 60 minutes

You need a computer and Java basics. Use a JDK supported by your setup, a local CLI, and a test framework or a small self-checking test runner. Record versions and commands.

1. Download and extract this ZIP into your own project folder. Open student-workbook.docx in a compatible editor or upload your own copy to Google Docs. Open CSVs using Excel, Calc or your chosen data tool; preserve an untouched raw copy. Open this README in a text editor, or use student-guide.html in a browser.
2. Read starter-brief.txt and the clarifications below. Create Brief, Research, Build, Test and Final folders.
3. Record your tool/version, one learning goal and a realistic 6–8 hours/week schedule. Complete one tiny example before scaling up.
4. Use worksheet-01.csv through worksheet-06.csv for the matching checkpoint; CSVs are blank, expandable templates and do not contain formulas. Calculate in your own working file. The DOCX has the worked examples and room for narrative.
5. Keep evidence-log.csv and file-index.csv throughout. A blank or not-run test is not a pass.

## Project rules and worked checks

Use items.csv for fixed total stock. Dates are positive inclusive project days. Two reservations overlap when startA≤endB and startB≤endA. Capacity must be checked for every day in the requested range using active reservations only. Day 3 ending and Day 3 starting overlap; Day 3 ending and Day 4 starting do not. Quantity is a positive integer. Reject unknown items, invalid ranges and excess concurrent demand. Cancel is idempotent. Persist active/cancelled records and include a reset command. A plain CLI is fully acceptable; Spring, cloud accounts and an enterprise database are optional. Keep domain decisions separate from input/output code.

## Six checkpoints

### 01 Model precise rules

Target: project Day 7.

Task: Define classes,invariants and service boundaries;run Java.

Hand in: Diagram,use cases and setup README.

Worked method: Two inclusive reservations overlap when startA ≤ endB and startB ≤ endA. Day 3 touching Day 3 overlaps.

Acceptance check: Explicit overlap rule;separate logic from I/O.

### 02 Implement the domain

Target: project Day 14.

Task: Create models,validation and repository abstraction.

Hand in: Code,seed and examples.

Worked method: Reject quantity 0 and end_day < start_day before storing a reservation.

Acceptance check: Invalid objects cannot silently enter storage.

### 03 Complete reservations

Target: project Day 21.

Task: Build reserve,cancel,availability,persistence via CLI/API.

Hand in: Working service and usage examples.

Worked method: For a projector on Days 2–4 and another on Days 4–5, Day 4 uses both units. Check the maximum demand per day.

Acceptance check: Allow nonoverlap;reject excess overlap.

### 04 Test boundaries

Target: project Day 28.

Task: Automate dates,quantity,cancellation,restart tests.

Hand in: 10tests,results and defects.

Worked method: Cancelling twice should not restore stock twice. Availability should ignore cancelled reservations consistently.

Acceptance check: Cover touching date boundaries,duplicate cancel,unknown item.

### 05 Improve reliability

Target: project Day 35.

Task: Refactor responsibilities,logging and exceptions.

Hand in: Revised project,architecture and release notes.

Worked method: Put overlap validation in one domain service so the CLI and API cannot apply contradictory rules.

Acceptance check: No swallowed exceptions/duplicate rules;document concurrency limits.

### 06 Hand over professionally

Target: project Day 45.

Task: Provide setup,reset,workflow examples and rationale.

Hand in: Source,README,tests and demo.

Worked method: Demonstrate one accepted booking and one rejected overbooking with explicit quantities and inclusive days.

Acceptance check: Reproduce successful reserve and rejected overbooking.

## Submission and feedback

Day 1 is the learner start date agreed with the mentor. The Classroom targets are relative; no fixed calendar deadline is imposed by this master class. Complete 00, checkpoints 01–06 and the final handover. Checkpoint 07 is optional and needs an agreed extension scope. There is no automatic completion/certificate threshold; the mentor reviews the evidence against the published criteria. No response-time guarantee is specified; confirm review timing with your mentor.

In the matching assignment, choose Add or create, attach your own completed worksheet and required project files or viewable links, then Turn in. Include editable source and a PDF or README explaining how to inspect it. A screenshot alone cannot replace working code/model where required. Use CS_Track_Wxx_YourName_v1 and increase the version after feedback. Check reviewer access without making private work publicly editable.

If blocked, spend 20 minutes reducing the problem, record expected/actual results and attempts, then ask one focused question in a private comment. If peers are unavailable, use the stated self-review/role-play alternative and label it. A real runnable environment is required for coding tracks; resolve access before committing. Do not present a simulation as a real test or claim measured improvements without evidence. Credit external work and AI assistance and explain your own checks. No purchase, public deployment or real outreach is required.

## Final handover checklist

- Editable source opens from a fresh extracted copy.
- README gives exact setup, start, reset and test steps where relevant.
- Raw and working data, assumptions and units are distinguishable.
- Every required deliverable is in the file index.
- Tests have actual evidence, including failures and unresolved limits.
- Rights, sources and AI assistance are disclosed.
- Final reflection states one limitation and a next step.

## Official learning references

- java: https://dev.java/learn/

Use the current official setup instructions and record your actual versions. These references supplement the self-contained project brief.
