# Workflows

## First exercise

During Day 1 H1, draft the Order/Trade contract yourself. Generate the architect brief and ask it for one missing validation case. Keep Day 1 H2 and its cold DSA slot for your own attempt. In later delivery slots, give the developer one bounded change and reserve time to check its diff and explain it.

Run `py -3 ai-harness/harness.py brief 01 architect --mode learning` from the repo root. Use `developer`, `qe` and `reviewer` for subsequent roles. Add your actual [task packet](../prompts/task.md). The tool prints a prompt and never launches an agent, changes code or sends material to a model. A separate reviewer session may use the same underlying model.

## Verification loop

1. Freeze task, scope and acceptance before implementation.
2. Give QE the contract and a real build or test report. Capture executed checks and one negative trace.
3. Ask for an independent review using a separately named session. Record blockers and evidence.
4. Create a private JSON packet following the [evaluation packet fields](../evaluations/README.md). Run `py -3 ai-harness/harness.py gate .lab-state/my-packet.json`. Revise and rerun when a reported check fails, is skipped, or lacks evidence.
5. Treat `ready-for-human` as the point to inspect the diff, review claims and approve or request changes. The packet is a record of reported evidence. The gate cannot authenticate a claimed command or reviewer identity.

Run `py -3 ai-harness/harness.py eval` for the synthetic regression fixtures. The CI step runs them without a model, keys or network.

## Measure a comparable pair

Before either attempt, choose two comparable tasks with the same unit definition and acceptance rubric. Avoid redoing an identical exercise from memory. Record a quality gate such as one negative scenario plus the same contract checks. Log one baseline and one assisted run under the same pair ID in the dashboard. Include elapsed minutes from requirement through review and correction, accepted units, manual interventions, defects a reviewer missed, acceptance checks passed/total, rework minutes, a short evidence reference, and an unaided explanation score. Score explanation 0 for unable, 1 for mechanism, or 2 for invariant, failure trace and trade-off. Enter tokens and cost only when known.

Accepted output per hour equals accepted units divided by elapsed hours. AI leverage equals the assisted rate divided by the baseline rate. A pair with a failed quality gate or zero accepted baseline yields no comparable ratio. A single matched pair is an observation. Use multiple pairs before generalizing and disclose task differences. Record model/session details, test quality and the time an agent added as well as the time it saved. References can be local reports or synthetic commit IDs. The trials are reported evidence until reviewed.
