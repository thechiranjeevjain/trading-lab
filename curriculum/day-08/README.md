# Day 08 — Wed 23 Dec 2026 — RFQ and streams (2h)

[Day 07](../day-07/README.md) · [Timetable](../SEMESTER.md) · [Progress](../PROGRESS.md) · [Day 09](../day-09/README.md)

## Objectives and prerequisite recap

Bring Pricing.Price and model one client accepting a quote. Supply a logical clock.

By the end, implement or demonstrate the contract below, reproduce its negative case, and defend the design using the stated constraints.

## From intuition to engineering

An offer ticket belongs to one shopper and has an expiry. It can be used once.

Firm RFQs bind the client, side, size and accepted price. A stream observation indicates a price at an instant; its use as an executable quote needs separate semantics.

## Schedule in Asia/Kolkata

| Hour | IST | Lab activity | Minute marks within the hour | Evidence |
|---|---|---|---|---|
| H1 | 07:00–08:00 | Implement quote IDs, expiries, notional sizes, RFQ state machine and stream feed | 00–10 reading · 10–20 invariants · 20–50 practical · 50–55 capture · 55–60 break | RFQ states, exclusive TTL and quote stream sketch |
| H2 | 08:00–09:00 | Test expired quote, wrong client, duplicate acceptance; state transition exercise; commit | 00–10 tests · 10–30 DSA · 30–45 debug or refine · 45–55 viva/commit · 55–60 break | Wrong-client, duplicate, full-live-set and expiry case results |

## Ten-minute reading

Start with [the lab notes](../../docs/architecture/ENGINE.md). Spend five minutes on the prerequisite and five on the relevant upstream manual in the [reading map](../../docs/READINGS.md#day-08). Write down the failure or invariant the reading helped clarify.

**Concept companion.** [Dealer pricing, inventory signs and hedging](../../docs/learning/MARKETS.md#bank-pricing-and-inventory). Use it inside the existing reading or viva block.

## Assignment and acceptance

1. Read [Day08ExerciseTest](../../curriculum/src/test/java/org/tradinglab/bank/Day08ExerciseTest.java) before editing [RfqBook.java](../../bank/rfq-engine/src/main/java/org/tradinglab/bank/RfqBook.java) (`org.tradinglab.bank.RfqBook`).
2. **Contract.** Implement issue and accept. Client BUY pays ask. Expiry is exclusive, IDs monotonically increase, wrong client leaves the quote intact and acceptance consumes it once. Reclaim expired entries before issuance and reject new offers above 256 live entries.
3. **Example.** Issued at 1000 with TTL 20 accepts at 1019 and expires at 1020.
4. **Hint ladder.** Enumerate unknown, live, expired and accepted states. Use a single owner for acceptance transitions.
5. **Common trap.** Recomputing price at acceptance silently breaks quote firmness.
6. **Stretch.** Replace the issuance-time scan with an expiry index and sketch a stream record with a sequence number.

```bash
./mvnw -q -Pexercises -Dtest=Day08ExerciseTest test
```

```powershell
.\mvnw.cmd -q -Pexercises -Dtest=Day08ExerciseTest test
```

The exercise starts red. Read the assertion or exception, capture a failing case, and run it again after your implementation. Save the exact command, its observed result and one issue or trade-off in your local evidence.

## DSA and viva

**DSA (20 min in H2).** Validate a sequence of bracketed lifecycle events.

**Pattern and evidence.** Stack and explicit transition failures.

1. Who may accept a quote? Follow-up: principal identity at ingress.
2. Why bind size? Follow-up: partial acceptance.
3. Where do retries resolve? Follow-up: accepted but response lost.

Score each viva answer 0 for missing or unsafe, 1 for the mechanism or basic trade-off, 2 for the invariant, a concrete failure trace, and a justified trade-off. Ask the mentor to withhold the reference until after an attempt.

## AI engineering practice

**H1 · Delivery mode.** After implementing the core expiry rule, give QE a quote timeline and review its generated boundary cases against the elapsed-time rule.

Use the existing block for this activity. Open the [harness workflow](../../ai-harness/README.md) and keep the evidence with your study session.

## Exit ticket

- [ ] Explain the central invariant in plain language.
- [ ] Implement or demonstrate the assigned behavior unaided.
- [ ] Run the exact suite, record test count and pass all critical checks.
- [ ] Reproduce a failure and identify its cause.
- [ ] Measure the operation or justify its bounds with units and assumptions.
- [ ] Defend at least one design trade-off under a viva follow-up.

Score each 0–2. Pass at 9/12 with all critical correctness and safety checks. Save date, command, result, one miss, next drill and commit hash in [progress](../PROGRESS.md).

Suggested commit message `lab(day-08): complete rfq and streams 2h`.
