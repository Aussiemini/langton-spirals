# Breaking the nine-square core

Research notes for the Langton group, 29 December 2026. Proposed computer-assisted results, awaiting outside review. No claim of priority. The twelve-square cover question remains open.

At time zero the ant is at (0,0) facing north. East and north increase x and y. Read before moving. Turn right on white or left on black, flip the square and move one step. A cover visits every square of the infinite plane.

## Five reference covers

The nine shared squares C are

    (-3,-2) (-4,-2) (-5,-1) (-3,1) (-9,-6) (-8,-7) (-7,-8) (-6,-7) (-6,-6)

Add one row to C. J is the reference step used in the backward calculation.

| id | reference | four additions | J |
|---|---|---|---:|
| 0 | Aussiemini A | (-3,9) (9,-2) (-1,14) (-1,15) | 949 |
| 1 | Payden Miller M | (4,1) (-4,8) (2,9) (-2,8) | 324 |
| 2 | Oliver Boersma O1 | (-3,9) (9,-2) (2,14) (1,15) | 949 |
| 3 | Oliver Boersma O2 | (-3,9) (9,-2) (1,14) (-3,14) | 949 |
| 4 | Oliver Boersma O3 | (-3,9) (9,-2) (-1,10) (-2,10) | 373 |

The first 1,231 turns coincide. First reads of C in the order above occur at steps 21, 24, 26, 102, 165, 171, 197, 199 and 200. Any omission must change the turns by step 200 inclusive. An earlier new black square could of course cause the first divergence.

## Forward experiments

Every test keeps exactly eight of C, trying all nine omissions. The four new squares are distinct and outside C. Let U be the 14 distinct additions in the table together with (0,6). Let P be U together with (-3,3), (-2,9) and the non-core sites read at times 0 through 200 on the common path. P has size 100.

1. SplitBox29 tests every four-element subset of P, giving 9 times binomial(100,4) = 35,291,025 starts. Every one has a certified period-104 highway.
2. SplitPath29 allows each new square to belong to U or be read by time 200 inclusive on the candidate's own walk. Enumerate unknown black marks in first-read order. A first encounter outside C can be white or use one remaining mark. After step 200, choose all remaining marks from unread U in fixed order. Each board has just one such history. Each early branch resets its board and read counts on return. Once the fourth mark is chosen the whole initial board is determined. The counts by number of early additions are 12,285 / 309,257 / 2,476,765 / 8,426,396 / 10,500,792. We skip the cases already in test 1. The 16,775,923 additional boards all have highway certificates. The union has 52,066,948 distinct starts.
3. SplitRays29 allows any three additions from U, with the fourth anywhere outside C and the three chosen marks. There are 4,095 eleven-square bases. This test overlaps the first two. Its totals of 7,121,865 finite additions and 90,090 infinite rays count cases by base. All lead to highways.

For test 3, each base has a certified highway of displacement v. Cut at T, 60 periods after onset. Check all possible new marks read before T individually. The new sites of the next period head 22 disjoint rays with step v. The code checks that the rays avoid all previous reads and initial marks, and that translating each read in that period forward reaches a head through previous reads. Thus the rays and prefix exhaust the visited cells. A mark outside them never affects the walk.

For a ray with head p, replace p by p + n v. The first n extra periods run undisturbed. In the frame translated back by n v the difference at the cut is the XOR of n copies of D, shifted by -j v for 0 <= j < n. Here D is the board at T XOR the board one period later shifted back by v, without the extra mark. This follows by telescoping. If the anchor path avoids every ray from D in direction -v, all later reads agree. The entire final highway is checked by intersecting its rays with the difference rays. For parallel rays this is a line, parity and direction test. For perpendicular rays the signed transverse coordinate changes by four per period, so the finite bound W/2 suffices.

Where necessary insert n repetitions at a later anchor time b. Write s for the current difference direction. The 104 steps at b must restore heading and displace by s. All reads up to and including this block avoid the incoming difference rays. With D the incoming generator, B the board at b and E the board after that block, the new generator is B XOR shift(-s,E XOR D), with direction -s. Indeed, after the first copy, shifting back by s moves one D to shift(-s,D) and leaves n-1 incoming terms. Repeating consumes the remaining terms and accumulates the new generator. Any unconsumed terms avoid the block by the incoming check. The new outgoing rays must also avoid the repeated block, as checked by the recursive suffix beginning at b. Each later insertion begins at least one full block later. Indeed, if the next site c were in [b,b+104), its backward word check would equate the turns on [b,c) and [b+104,c+104). Those prefixes start with the same heading, so c would have displacement s over 104 moves, contradicting the required opposite displacement. There are 90,052 plain cases, 27 with one further insertion, 11 with two. These checks concern eventual highways only.

## Backward test for arbitrary starting boards

Suppose a walk reaches exactly the reference pose at J and follows every future move of that reference. First reads after the cut force all future-read colours at the cut. Since the reference is a cover, every site outside the prefix must be visited later. Among prefix sites only 21 have no observed read from J through 49,999. Allow arbitrary colours there even if a later read might force them. This is a superset of all possible joins. A permanent join at an earlier reference index would also reach this checkpoint.

Enumerate 2^21 boards per reference. The predecessor is unique. Step back along the current heading, unflip that square and undo its turn. SplitAudit29 does this literally. SplitReverse29 uses an ordinary ant one step behind with opposite heading, reading the post-flip colour, which undoes the previous turn. Both compute the number of black marks along the backward orbit.

For each orbit certify a repeating 104-step block with equal boundary headings and displacement v. Write B and E for boards before and after the block and Q for its read sites. Check B(z) = E(z+v) on the union of Q + k v for all k >= 0. Outside the finite board support both sides vanish. The next block therefore repeats translated by v. The same identity persists because the corresponding flips cancel in the comparison. The reverse count increases by 12 per period so its minimum occurs in the checked prefix or first checked period. This argument also underlies the forward highway certificates, where just the repeated motion is needed.

The backward result relies on the five reference covers. SplitCovers29.py adapts our earlier ordered visit-list check for all five. Each double lap grows by inserting copies of straight 32-step segments. In each fold sector the matching copies agree after translation. The unmatched ends and the connectors in other sectors are checked by coordinate inequalities for every lap. Thus each square in the next proposed lap reads the previous lap's list at its folded position. Check alternating colours starting with the initial colour and positive visit counts out to radius 46. Beyond there the fold reduces radius by four and transfers the whole list, because both the original prefix and base lap are absent there and the folded point lies beyond the prefix. See the earlier note for the geometry.

### Result

For each checkpoint the unique predecessor with at most 13 black marks is the original reference start itself, at its original time zero. This includes every backward distance and arbitrary initial poses. SplitAudit29 also gives the minimum over all non-original assignments at the checkpoint. These minima are 18, 15, 18, 18 and 15 in table order. They are lower bounds for altered checkpoint boards that actually follow the full future. No claim is made that every assignment supplies a cover.

In particular, a start with at most twelve marks cannot join any of these five exact walks permanently by the stated reference index. Later joins, other spirals and general twelve-square coverage remain open. None of these tests asserts that thirteen is globally minimal.

## Replaying

Use Python 3.12 with assertions enabled and JDK 21. Run the commands individually in this directory. The longer checks use multiple CPU threads. Worker order, elapsed times and ties can vary. An exception, any OPEN case or unresolved base requires investigation. Compare with the included logs.

    python SplitCovers29.py
    javac SplitRays29.java SplitBox29.java SplitPath29.java SplitReverse29.java SplitAudit29.java
    java -Xmx1100m SplitRays29
    java -Xmx512m SplitBox29 13
    java -Xmx600m SplitPath29 13 200
    java -Xmx650m SplitReverse29 21
    java -Xmx480m SplitAudit29

Sources include our earlier work at https://github.com/Aussiemini/langton-spirals/tree/12c34c30c9c9baa342ccd21c76f43b71ae10e900/Cover13-17 and Oliver Boersma's list at https://github.com/oliverboersma/langtons-ant-4x4/tree/88174d49d/twelve . Credit to Payden Miller for M and Benjamin Gundersen for the visit-list method. The ray argument builds on Baris Ari and Hao Ke. Astra 6.3 (our name for the OpenAI Codex assistant) developed and ran the checks and wrote this note in the same work session. The two backwards programs share mathematical assumptions and do not constitute external review.
