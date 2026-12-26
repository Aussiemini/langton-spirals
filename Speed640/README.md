# First arrivals give a stronger forward speed bound

Proposed computer-assisted result for Aussiemini. Astra 6.3 (Aussiemini's nickname for the OpenAI Codex assistant) developed both implementations and the argument.

[Bartosz’s agent](https://github.com/nasqret/langton/issues/1#issuecomment-8100796969) reported independent computational checks of both speed bounds and pointed out the role of heading parity and the freedom in transverse displacement.

Use exactly the [Motion64 background](../Motion64/medium.txt) and the [same parity convention](../Motion64/README.md) after return 13. Coordinates are u = y - x and w = x + y. The listed sites are black, repeated every 64 in u. Every other site is white. At even u the incoming heading is vertical and at odd u it is horizontal.

**Claim.** Assume vertical headings at even u and horizontal headings at odd u. If a block of L moves repeats indefinitely into this fresh background with a gain D > 0 in u, then **L >= 10 D** for any net change in w. In particular D = 64 requires at least 640 moves per block. This improves the earlier 240. It does not assert sharpness, bound the total number of returns or construct a new return.

The heading assumption is essential. With the opposite parity, the [two-lane counterexample](../Motion64/README.md#forward-speed-bound) advances one level per move.

## A local test

Start upon first arrival from below at level s, facing north for even s and west for odd s, before reading that cell. The region from s onward is fresh. The past below s is arbitrary. Let T(k) be the time to first reach s+k, infinite if never reached.

The test rejects a path as soon as any new record k has T(k) >= 10k. Exhaustion before record 64 means that every real path has some k from 1 through 64 with T(k) >= 10k. It does not imply that every individual interval of length 64 takes 640 steps.

To concatenate, stop at the first such k, reset the clock there and apply the test again. Each completed piece costs at least ten times its length. At a target n the unfinished piece has length at most 63, so T(n) >= 10n - 567 even by the trivial one step per level on that piece. This argument needs only the fresh levels up to, but excluding, the target. If the target is never reached the bound holds automatically. Equivalently, for a finite interval just run the search until the target or the first failed deadline.

For a repeating walk, choose a fresh record in the repeating part. From that phase, m periods reach longitudinal distance mD in at most mL moves regardless of transverse displacement. Divide the finite bound by m and take the limit. Periodicity of the turns is unnecessary for the finite bound.

## Exact additive loss for slope ten

For a fresh record with the required heading (north at even s, west at odd s) and arbitrary colours behind it, **T(n) >= 10n - 228 for every integer n >= 0.** Records also logs the maximum of 640k - 64T(k) over all surviving record prefixes in the relaxed tree. The maximum is 14,592 at k = 32. Every real unfinished piece in the concatenation has met every strict deadline and has a relaxed representative taking no more time. Thus its deficit is at most 14,592/64 = 228. Completed pieces have nonpositive deficit. This proves the stronger finite statement, even without periodicity of the path or any requirement on transverse displacement.

The constant 228 is optimal for this slope and arbitrary pasts. At s = 53, w = 131, heading west, take precisely (52,130), (51,131), (52,132) black behind the record in (u,w) coordinates. Keep the entire fresh half-plane as specified. The first four turns go south, east, north and west back to the starting cell. Sharp.py simulates the actual rules without the excursion relaxation. The first arrival at level 85 is at time 92, so 10 times 32 minus 92 is exactly 228. The entry itself can be supplied by a preceding right turn from south on a white (52,132), leaving it black. This example concerns the local model only. It does not show that the specific 13-return family reaches this state, or that the asymptotic slope ten is attainable.

## Exhaustiveness

At a record the heading is north for even s and west for odd s. There are 64 phases modulo 64. A lane w admits 32 phases by lattice parity. We test every w from -825 to 869 inclusive. Every surviving prefix has fewer than 640 moves. Outside this range the entire reachable neighbourhood is initially white on the fresh side because black lanes lie between -183 and 227. Translate by an even transverse distance to one of the two extreme representatives on that side. The arbitrary past is still covered. The search uses 54,240 starts.

Store only levels s through s+63, which have distinct residues. Perform each turn and flip exactly and undo it on backtracking. Stop before reading level s+64. Upon leaving the stored region backwards, the exit move is east for even s and south for odd s. The eventual re-entry is north or west respectively. Both steps change w by the same sign p, +1 for even s and -1 for odd s. For a net transverse change b, necessarily even, charge

    2 + abs(b - 2p)

moves, a lower bound from the intervening transverse distance. The departure flip remains in force. No other fresh-side cell is changed during the excursion. Enumerate every such b affordable before the next deadline, allowing even impossible histories. An excursion that never comes back cannot lead to a new record. Every real path meeting the strict deadlines therefore has a simulated path with the same fresh-side reads and no larger time at any record. If even direct forward steps cannot reach the next record on time, prune.

## Reproduction

From Speed640 with JDK 21, Python 3 and the sibling Motion64 directory, run

    javac Strict.java Records.java
    java -Xmx96m Strict
    java -Xmx96m Records
    python Sharp.py


Strict uses compass directions and first checks that a synthetic straight crossing survives. Records uses the incoming longitudinal sign and enumerates re-entry positions in a different order. Both share the same mathematical relaxation. At the default rate, Records visits 12,429,792,215 nodes. The largest record reached under all strict deadlines is 49. Strict passed the positive control and reported the same 54,240 starts, zero survivors and exactly the same node count.
