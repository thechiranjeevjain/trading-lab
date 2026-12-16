# Exact DSA questions by day

Use the scheduled H2 slot. Each practice day has one recall question and one Java problem with a checkable result. For 20 minutes, use 3 minutes to recall, 14 to solve, and 3 to test and explain complexity. For 30 minutes use 5, 20, and 5. Shorter slots are labelled below. Open cold round prompts when their timer starts. Scores and completion depend on your own attempt.

The lesson brief and dashboard show **Existing Java exercises** on days with matching local practice or review files. Use the links within the scheduled time and open the references after your attempt.

## Day 01 — Two Sum

**H2 · 20 min. Warm-up.** If the current value is 3 and the target is 7, what other value must already have appeared?

**Problem.** Given an int array and a target, return any two distinct zero-based indices whose values sum to the target. Return an empty result if no pair exists. Use arithmetic that handles the full int range.

**Checks.** `[8,3,5,2], 7 → [2,3]`. `[4,4], 8 → [0,1]`. `[1,2], 8 → []`.

## Day 02 — Merge two sorted iterators

**H2 · 20 min. Warm-up.** What is the minimum information needed to select the next item from two sorted inputs?

**Problem.** Lazily merge two ascending iterators of keyed records. Emit equal keys from iterator A before B. Preserve each iterator’s order and keep only bounded lookahead.

**Checks.** A `[(1,a),(3,b)]`, B `[(1,c),(2,d)]` → `[(1,a),(1,c),(2,d),(3,b)]`. Test one empty input and repeated equal keys within one input.

## Day 03 — Merge k order streams

**H2 · 20 min. Warm-up.** For three sorted streams, which items can be the very next output?

**Problem.** Merge k timestamp-ordered iterators into one ascending stream. Break equal timestamps by input stream index, then preserve the order within a stream. Empty streams are valid.

**Checks.** A `[(1,A1),(4,A2)]`, B `[(1,B1),(4,B2)]`, C `[(2,C1)]` produce IDs `[A1,B1,C1,A2,B2]`. Explain memory and total work for n emitted events.

## Day 04 — Minimum meeting rooms

**H2 · 30 min. Warm-up.** Can a meeting ending at time 4 share a room with one starting at time 4?

**Problem.** Given unsorted half-open intervals `[start,end)` with `start < end`, return the smallest number of rooms that can accommodate all meetings.

**Checks.** `[[2,5],[1,4],[5,7],[3,6]] → 3`. `[[1,3],[3,5]] → 1`. Empty input → 0.

## Day 05 — Can all courses finish?

**H2 · 30 min. Warm-up.** What property makes a course eligible to start?

**Problem.** Given n courses labelled `0…n-1` and directed edges from prerequisite to dependent, decide if all courses can finish. Include isolated courses.

**Checks.** n=4 and `[(0,1),(1,2)]` → true. Add `(2,0)` → false. A self-dependency is false.

## Day 06 — Sliding-window maximum

**H2 · 20 min. Warm-up.** A new value exceeds a smaller value still in the window. Under what condition can the smaller value be discarded?

**Problem.** Given n ints and valid window size k, output the maximum for every contiguous window of length k.

**Checks.** `[-2,5,1,4,0], k=3 → [5,5,4]`. For k=1, output the original array. Test all-equal values.

## Day 07 — Allocate the next free integer

**H2 · 20 min. Warm-up.** What operation asks for the smallest available value greater than or equal to a request?

**Problem.** Maintain free integer IDs in a fixed inclusive range. For each request, allocate and remove the smallest free ID at least as large as the request. Return empty if no eligible ID remains.

**Checks.** In `[6,9]`, requests `[7,7,6,7,6]` → `[7,8,6,9,empty]`. Test a request above the maximum.

## Day 08 — Bracketed lifecycle

**H2 · 20 min. Warm-up.** After reading `([{`, which closing symbol would be legal next?

**Problem.** Given a string containing only the characters `()[]{}`, decide whether opens and closes are correctly paired and nested. The empty string is valid.

**Checks.** `{[()]} → true`. `([)] → false`. `] → false`. `(() → false`.

## Day 09 — Aggregate position deltas

**H2 · 20 min. Warm-up.** If two fills refer to the same currency, what should the data structure key on?

**Problem.** Given currency codes and signed long position deltas, total each currency. Remove zero totals and return entries ordered by currency code. Reject overflow.

**Checks.** `[(EUR,7),(USD,-2),(EUR,-7),(USD,5)] → [(USD,3)]`. Adding `1` after `Long.MAX_VALUE` for the same code is an error.

## Day 10 — Minimum jumps

**H2 · 20 min. Warm-up.** How can you represent all indices reachable within a fixed number of forward jumps?

**Problem.** Each nonnegative array value is the maximum forward jump from that index. Return the minimum jumps from index 0 to the final index, or -1 if unreachable.

**Checks.** `[2,2,0,1,1] → 3`. `[1,0,2] → -1`. A single element needs zero jumps.

## Day 11 — Interleave producer streams

**H2 · 30 min. Warm-up.** Which position must be remembered for each input that has not ended?

**Problem.** Alternate one item from each of two finite iterators, starting with A. Preserve source order. When one ends, stream the other's remaining items with bounded lookahead.

**Checks.** A `[a1,a2]` and B `[b1,b2,b3]` → `[a1,b1,a2,b2,b3]`. Test one empty input and equal item values.

## Day 12 — Alien dictionary and cold coding

**H2 · 30 min. Warm-up.** When comparing two words in sorted order, which position supplies a reliable character-order constraint?

**Problem.** Given words already sorted in an unknown lowercase alphabet, return the lexicographically smallest ordering of the distinct characters compatible with the input. Return empty for a cycle or if a longer word precedes its own proper prefix.

**Checks.** `["ga","gb","hb"] → "abgh"`. `["abc","ab"] → empty`. `["z","a","z"] → empty`.

**H4 · 45 min.** Open the [Cold Java coding I prompt](SENIOR_ROUNDS.md#dsa-one) when the timer starts.

## Day 13 — Queue with two stacks

**H2 · 20 min. Warm-up.** What happens to element order when you transfer a whole stack into another stack?

**Problem.** Implement `offer`, `poll` and `peek` using two stacks. Poll and peek return empty when there are no elements. Explain amortized operation cost.

**Checks.** Offer 4, offer 8, peek → 4, poll → 4, offer 9, poll → 8, poll → 9, poll → empty.

## Day 14 — Fixed-capacity circular deque

**H2 · 20 min. Warm-up.** In an array of length 4, what is the next physical index after 3?

**Problem.** Implement insert and remove at both ends using a fixed array. Insertion at capacity returns false. Removal from empty returns an empty result. Capacity can be one.

**Checks.** Capacity 2. Add last 4, add first 3, add last 9 → false, remove last → 4, add last 8 → true, remove first → 3.

## Day 15 — Two-problem online assessment

**H2 · 60 min.** Open the [two OA problems](SENIOR_ROUNDS.md#online-assessment) when the block starts. Use the scheduled two-problem clock and leave the normal warm-up for a practice day.

## Day 16 — LRU cache

**H2 · 20 min. Warm-up.** What two operations need to be fast when a cache hit changes eviction order?

**Problem.** Implement fixed-capacity LRU `get` and `put` in Java with expected constant time. A hit and an update make an entry most recently used. Missing keys return empty.

**Checks.** Capacity 2. Put (1,10), put (2,20), get 1 → 10, put (3,30), get 2 → empty, get 3 → 30. Test capacity one and updating an existing key.

## Day 17 — Kth largest in a stream

**H2 · 20 min. Warm-up.** If you only care about the largest k values seen so far, what single boundary value determines whether a new value should enter?

**Problem.** Implement a stream operation `add(value)` that returns the kth largest value seen so far, counting duplicates. Return empty until k values have arrived.

**Checks.** k=2; additions `[3,7,5,7]` → `[empty,3,5,7]`.

## Day 18 — Snapshot array

**H2 · 30 min. Warm-up.** If an index changed at versions 1 and 5, which value belongs to version 4?

**Problem.** Implement `set(index,value)`, `snap()` returning consecutive IDs from 0, and `get(index,snapId)`. Unset entries start at zero. Multiple sets before a snapshot keep the final value.

**Checks.** Set index 1 to 8, snap → 0, set it to 11, snap → 1, get(1,0) → 8, get(1,1) → 11, get(0,1) → 0.

## Day 19 — Time-based key-value store

**H2 · 30 min. Warm-up.** Which search boundary gives the latest timestamp at or before a requested time?

**Problem.** Support `put(key,value,timestamp)` and `get(key,timestamp)`. Each key's writes have strictly increasing timestamps. Return the latest value with timestamp at most the query, or empty.

**Checks.** Put A=green at 2 and A=red at 7. Queries at `[1,2,6,7,9]` yield `[empty,green,green,red,red]`. Explain what changes for out-of-order writes.

## Day 20 — Split array to minimise maximum load

**H2 · 20 min. Warm-up.** If a candidate maximum load is feasible, what happens when the allowed load increases?

**Problem.** Split an array of nonnegative workloads into exactly k nonempty contiguous groups, with `1 ≤ k ≤ n`. Return the smallest possible largest group sum.

**Checks.** `[4,3,5,2], k=2 → 7`. Test k=1, k=n and workloads whose total exceeds int range.

## Day 21 — Repeated length-k sequences

**H2 · 20 min. Warm-up.** What additional check is needed if two different sequences have the same hash?

**Problem.** Return every distinct length-k contiguous sequence that occurs at least twice in an int array. Overlapping occurrences count. Output repeats in order of their first occurrence.

**Checks.** `[1,2,1,2,1], k=2 → [[1,2],[2,1]]`. Test k=1, k=n and no repeats.

## Day 22 — Cold Java coding II

**H2 · 45 min within the lesson block.** Open the [cold sliding-window variation](SENIOR_ROUNDS.md#dsa-two) at minute 10 of H2. Save edge cases and the changed-constraint answer when the timer ends.

## Day 23 — Longest dependency chain

**H2 · 20 min. Warm-up.** When a job has several prerequisites, which predecessor finish time determines its earliest possible start?

**Problem.** Given a DAG of jobs with positive durations and unlimited workers, return the earliest time by which every job can finish. Return invalid if the dependency graph contains a cycle.

**Checks.** Durations A=2, B=4, C=3, D=5 with A→B, A→C and C→D produce 10. With no edges the same jobs produce 5.

## Day 24 — API compatibility round

H2 is reserved for the [API change and code review](SENIOR_ROUNDS.md#lld-api-review). Use the remaining timeboxes for the Day 24 lab.

## Day 25 — Clone a cyclic undirected graph

**H2 · 30 min. Warm-up.** Why does a graph clone need an original-to-copy mapping before exploring neighbors?

**Problem.** Given a reference to one node, deep-copy its reachable undirected graph. Preserve neighbor relationships and use node identity even when two nodes share a label.

**Checks.** A triangle A–B–C–A produces three new nodes with the same edges. Test a null root and two distinct neighbors with equal labels. No clone may point to an original node.

## Day 26 — Longest window under a spread cap

**H2 · 30 min. Warm-up.** What information do you need to know whether dropping the oldest element changes the minimum or maximum?

**Problem.** Given a nonnegative cap, find the length of the longest contiguous window for which `max - min ≤ cap`. Return zero for empty input.

**Checks.** `[2,6,4,5,3], cap=2 → 3`. `[7,7,7], cap=0 → 3`. Try extreme int values to check subtraction.

## Day 27 — Running median

**H2 · 18 min.** Use 3 minutes to recall, 12 to solve and 3 to test.

**Warm-up.** If a stream has an even number of values, which two ranks determine the median?

**Problem.** Maintain an int stream and report the median after each insertion. Return a fractional result when needed and avoid overflow when averaging.

**Checks.** Insert `[8,1,5,2]` → medians `[8,4.5,5,3.5]`. Test two maximum int values.

## Day 28 — LFU eviction design

**H2 · 20 min, including evidence. Warm-up.** If several cache entries have equal frequency, which entry should an LRU tie-break evict?

**Problem.** Sketch a fixed-capacity LFU cache that targets constant-time get and put. New entries start at frequency 1. A successful get or update increases frequency. Evict least recently used among the minimum-frequency keys.

**Checks.** Capacity 2. Put (1,10), put (2,20), get 1, put (3,30) → key 2 evicted. Repeat without get 1 → key 1 evicted.

## Day 29 — Find the first bad sequence

**H2 · 20 min. Warm-up.** What assumption about the answers makes binary search safe?

**Problem.** An API `healthy(sequence)` covers sequence numbers 1 through n. It returns true before a single cutoff and false from the cutoff onward. Find the first false in logarithmic API calls, or return empty if all are healthy.

**Checks.** n=7 and the first false is 5 → 5. Test first false at 1, none false and n=0. Explain what fails if the predicate alternates.

## Day 30 — First redundant undirected edge

**H2 · 20 min. Warm-up.** What does it mean if an edge's endpoints already belong to the same connected component?

**Problem.** Process undirected edges on named vertices in input order. Return the first edge that connects vertices already joined by earlier edges, or empty.

**Checks.** `[(A,B),(C,D),(B,C),(A,D)] → (A,D)`. A duplicate edge is redundant on its second occurrence. Test a disconnected forest.

## Day 31 — Shortest path in a blocked grid

**H2 · 20 min. Warm-up.** If you can move one cell per step, what does a BFS layer represent?

**Problem.** In a rectangular grid, 0 means walkable and 1 blocked. Return shortest step count from the upper-left to the lower-right via orthogonal moves. Return -1 if either endpoint is blocked or no path exists.

**Checks.** `[[0,0,1],[1,0,0],[0,0,0]] → 4`. `[[0]] → 0`. Test a blocked endpoint.

## Day 32 — Strongly connected components

**H2 · 30 min. Warm-up.** In a directed graph, what must be true of two nodes in the same strongly connected component?

**Problem.** Given a directed graph with all vertices listed, group nodes so every member can both reach and be reached from every other member in its group. Include singletons. Group ordering is irrelevant.

**Checks.** A↔B, B→C, C↔D, D→E produce `{A,B}`, `{C,D}` and `{E}`. Test a listed vertex with no edges.

## Day 33 — Count subarrays with target sum

**H2 · 30 min. Warm-up.** If a running sum is s and a candidate subarray sums to k, what earlier prefix value would match?

**Problem.** Count all nonempty contiguous subarrays whose sum is k. Signed values and repeated prefix sums are allowed. Choose accumulator and result sizes that handle large inputs.

**Checks.** `[1,-1,2,0], k=2 → 4`. `[0,0], k=0 → 3`. Empty input → 0.

## Day 34 — Simplify an absolute path

**H2 · 18 min.** Use 3 minutes to recall, 12 to solve and 3 to test.

**Warm-up.** What should a parent-directory component do when the current position is already root?

**Problem.** Lexically simplify an absolute Unix-style path. Ignore empty components and `.`, process `..` without moving above root, and return a root-leading path without a trailing slash except root. Other names are literal.

**Checks.** `/a//b/../c/./ → /a/c`. `/../../ → /`. `/a/.../b → /a/.../b`. Explain why lexical rules alone cannot resolve symlinks.

## Day 35 — Top k frequent config values

**H2 · 20 min. Warm-up.** How can you decide which of two values ranks first when they have equal frequency?

**Problem.** Return the k most frequent distinct strings, ordered by descending count and then ascending lexicographic order. Return all distinct values if k is larger than their count. k=0 returns empty.

**Checks.** `["x","a","x","b","b"], k=2 → ["b","x"]`. Test ties and empty input.

## Day 36 — Flood fill

**H2 · 20 min. Warm-up.** When should a cell be marked visited so multiple neighbors do not enqueue it again?

**Problem.** Recolour the orthogonally connected region containing the start cell in an int grid. Region membership uses the start cell's original value. Diagonal neighbors are outside the region unless connected by an orthogonal path.

**Checks.** `[[2,2,0],[2,0,2]]` at (0,1), new colour 9 → `[[9,9,0],[9,0,2]]`. Test new colour equal to the original.

## Day 37 — Tasks with cooldown

**H2 · optional 15 min if the slot is used for DSA.** Use 3 minutes to recall, 9 to solve and 3 to test.

**Warm-up.** If cooldown is 2, how many time slots must be between two copies of the same task?

**Problem.** Given one-slot tasks by label and cooldown c, return the minimum slots to complete them with any ordering. Two executions of the same label require at least c intervening slots. Idle slots are allowed.

**Checks.** A×3, B×2, c=2 → 7. With c=0 the same input takes 5.

## Day 38 — Merge overlapping intervals

**H2 · 20 min. Warm-up.** Do half-open intervals `[3,6)` and `[6,7)` overlap?

**Problem.** Given unsorted half-open intervals with positive length, merge true overlaps to produce a sorted union. Keep intervals that only meet at an endpoint as distinct entries.

**Checks.** `[[6,7),[1,4),[3,6)] → [[1,6),[6,7)]`. Test one interval contained inside another.

## Day 39 — Bounded prefix suggestions

**H2 · 30 min. Warm-up.** How does a trie help you avoid inspecting words that cannot match a prefix?

**Problem.** Build a prefix dictionary for lowercase words. A query returns at most k distinct matching words in lexicographic order. An empty prefix matches the dictionary. Stop once k words are collected.

**Checks.** `["ask","alpha","asker","bid"]` with prefix `as` and k=1 → `["ask"]`. Prefix `ax` → empty. Include duplicate input and k=0.

## Day 40 — Edit distance

**H2 · 30 min. Warm-up.** What is the cost of transforming an empty string into a string of length m?

**Problem.** Return the minimum unit-cost insertions, deletions and replacements needed to turn one string into another. Matching characters cost zero.

**Checks.** `rest → reset` costs 1. `cat → cut` costs 1. Empty → `bid` costs 3. Test identical strings.

## Day 41 — Project handoff

H2 is reserved for the [capstone take-home and handoff](SENIOR_ROUNDS.md#portfolio-handoff). Use the lesson checks and the handoff prompt.

## Day 42 — Timed systems coding

Use the [concurrency prompt](SENIOR_ROUNDS.md#systems-java) in H1 and the [storage prompt](SENIOR_ROUNDS.md#systems-storage) in H2. Open each when its timer starts.

## Day 43 — Two HLD rounds

Use [bank FX design](SENIOR_ROUNDS.md#fx-hld) in H1 and [unfamiliar backend design](SENIOR_ROUNDS.md#general-hld) in H2.

## Day 44 — Hiring-manager rehearsal

Use the [behavioural and project deep-dive round](SENIOR_ROUNDS.md#behavioural) in H2.

## Day 45 — Final oral and capstone

Use the [integrated senior round](SENIOR_ROUNDS.md#integrated-final) in H1 and the day’s capstone evidence review in H2.
