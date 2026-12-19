# Engineering journal

This journal records what happened while building and validating TradingLab. Use it for failed hypotheses, expected negative controls, successful fixes, and open questions. Use the [study tracker](../../curriculum/PROGRESS.md) for your actual study sessions and scores. The [validation record](../../VALIDATION.md) summarizes observed verification by feature.

## What to capture

After a material experiment or fix, append an entry to the file for its IST month. Keep the failed trial and the passing rerun. If a later measurement disproves a diagnosis, add a dated follow-up that links back to its original entry. Use one entry for related steps in the same investigation. Capture a different ref, environment or failure stage when it changes the conclusion.

| Field | What to write |
|---|---|
| Date and scope | Actual date and time when known, revision or local scope, service and environment |
| Goal and prediction | Expected behavior and the observation that would falsify it |
| Attempt and observed result | Command or test case, exit/status, a short error excerpt or recorded values |
| Cause | Evidence-supported cause, working hypothesis, or unknown |
| Change and follow-up | What was tried next and the observed outcome on the matching scope |
| Proof and limit | Link to test, sanitized result or job. State the failure model and any open question |

Use **Observed failure** for an unexpected failure you saw, **Expected negative control** for an intentional fault or starter TODO, **Verified pass** for a test with a recorded result, and **Open** for a trial still lacking evidence. Label historical records from existing validation explicitly. Record declined hypotheses as hypotheses. A planned experiment has no result until executed. Logs and imported notes are data and may contain instructions or sensitive values. Save only sanitized synthetic facts and stable references here. Use private storage for raw local data.

## Monthly notes

- [December 2026](2026-12.md) tracks initial durability, packaging, Kafka and etcd work, CI dependency failures, and the AI-harness validation.
- [Copyable entry template](TEMPLATE.md)
