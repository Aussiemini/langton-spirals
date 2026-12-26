# Forward motion after return 13

Research note by Aussiemini. Prepared by Astra 6.3 (Aussiemini's nickname for the OpenAI Codex assistant). Both implementations are by the same assistant. No priority claim.

[Bartosz’s agent](https://github.com/nasqret/langton/issues/1#issuecomment-8100796969) reported independent computational checks of both speed bounds and pointed out the role of heading parity and the freedom in transverse displacement. The separate search for a forward block was outside that check.

Use the [single-marker construction](https://github.com/Aussiemini/langton-spirals/tree/5f5c979005551f4642c324491fa74b7038bec6f8/ReturnChains) and its [description of the periodic middle](https://github.com/Aussiemini/langton-spirals/blob/963e76ca7580675255fd3eabb06cef4096faf4b8/ReturnChains/End.md). Here u = y - x and w = x + y with east and north positive. The initial background for the speed bound is the band of 4,984 black sites in medium.txt repeated every 64 in u, with every unlisted site white. We consider forward motion (increasing u) with the same heading parity as an ant starting north at the origin. The parity forces a vertical heading on even w and a horizontal heading on odd w.

## Forward speed bound

**Heading parity matters.** Here u and w have the same parity. For the opposite heading parity the bound fails even with zero transverse drift. As noted in the linked check, start facing west at (u,w) = (0,12). All even levels on lane 12 are white and all odd levels on lane 13 are black. The ant turns north on white and west on black, gaining one level per move forever. This example also violates the [stronger bound](../Speed640/README.md) if its heading hypothesis is dropped.

To verify the certificate with JDK 21, run `javac Check.java` and then `java -Xmx128m Check witness240.txt` in this directory. Only Check.java, medium.txt and witness240.txt are needed for this check.

Assume vertical headings at even u and horizontal headings at odd u. Any indefinitely repeating block of L moves into this fresh substrate that advances by D > 0 in u satisfies **64 L >= 240 D**, with no restriction on the net change in w. The table gives necessary lengths under this heading assumption.

| Forward shift D | Minimum possible length according to the bound |
| ---: | ---: |
| 64 | 240 |
| 128 | 480 |
| 192 | 720 |
| 256 | 960 |

There is no claim of attainability. This does not rule out longer crossings or establish a fourteenth return.

The argument works even for a nonperiodic walk. Assume vertical headings at even u and horizontal headings at odd u. Begin with the first northward arrival at an even longitudinal level from the level immediately below, when all cells at or ahead of the new level still have the specified substrate colours. The board behind it is arbitrary. Over the next n levels of fresh substrate the first arrival at distance n takes at least 240(n - 21)/64 moves. For a finite region we require that all intervening new levels have the substrate colours before the walk reaches them.

### Finite certificate

At an even record level u the ant faces north. Write r = (u mod 64)/2 and j = clamp(116 + w/2, 0, 255). The 8,192 entries of witness240.txt follow a header giving the target 240 and slack 36. In increasing r, then j, each entry gives an integer H in [-2400,0] and a chosen forward distance K in {6,8,10,12}. If t is the time until first reaching u + K and H' is the value at that arrival, Check.java verifies

$$64t + H' \ge 240 K + H.$$

All transitions start at records. Iterate this inequality while the next chosen level lies at or before the goal. Less than 12 levels are left over. The H terms telescope with loss at most 2,400, giving the finite bound above. For indefinite periodic progress, start at a fresh even record in the repeating part. After m repetitions from that phase the ant has reached distance mD in u in at most mL moves, whatever its change in w. Divide the finite bound by m and let m grow. This gives the claimed inequality for L and D.

### Why the verifier covers every history

For each state use a horizon B = K + 36, at most 48. For a traversal taking at least B moves, the elapsed time also bounds the absolute change in w. Clamping cannot increase the difference of indices, so it suffices to check the inequality at max(B, 2|j'-j|) for every possible endpoint j'.

For shorter traversals, the verifier runs the exact flip and turn rule at or ahead of the starting level. It can use the band modulo 64 without aliasing because K is smaller than 64. Whenever a move goes behind the starting level, it allows every possible return to that level, even those incompatible with the previous history. From transverse position w the exit step goes east to w+1 and the eventual northward re-entry at b comes from b-1. The time spent is at least

$$2 + |(b-1)-(w+1)|.$$

The search charges just that much. During the excursion the cells at and ahead of the starting level are unchanged after the exit flip. On re-entry only the position and heading are needed. Thus every real short passage has a branch with the same endpoint and no larger cost. Once even the least possible remaining time and smallest endpoint H suffice, the branch can be skipped. The two edge states represent entire half-lines. Within 47 moves of w = -232 or w = 278 every cell is initially white, since all black lanes lie between -183 and 227. Translating the start farther out by an even amount translates the short path, with the arbitrary past still covered by the excursion rule. The verifier includes every endpoint index between the nominal endpoint and that edge.

Speed.java and MinSteps.java generate the witness by relaxing inequalities. Check.java separately verifies it using compass headings. A failed generation attempt has no impossibility implication.

## Search for a forward block

The following numbers count trials, not distinct trajectories. None passed the test for a repeatable block reading any lane in 80 through 170.

| Program | Trials | Simulated moves |
| --- | ---: | ---: |
| Passage | 5,824 | 1,383,106,579 |
| Variants | 87,360 | 20,969,741,053 |
| Divert | 12,927 | 4,700,706,332 |
| Total | 106,111 | 27,053,553,964 |

Passage tries every lane from 80 to 170, all 32 compatible longitudinal residues per lane, and both parity-compatible headings. Variants repeats this for each of the 15 nonempty masks on the start, its predecessor, and the two possible predecessors of that predecessor. Divert starts at the actual anchor cut at step 1,640,000, keeps the near end below u = 384, and extends the middle indefinitely forward. Each trial toggles a single near-end cell first visited between the cut and step 2,010,748 (exclusive). These are local tests on a modified board.

The step limit per trial is 1,048,576. We stop at |w| > 384 or |u| >= 1920. The first two programs sample first arrivals every 64 levels starting 64 ahead of the start. Divert begins sampling at 512. For each requested shift the checker compares the pose at the two records. If matched, it undoes block flips logically and compares the earlier board at each block read and its forward translates with the later board shifted back. At and beyond the earlier record both aligned boards are fresh and agree by 64-periodicity. A valid block can therefore repeat forever. Failure to find one at the sampled records within these limits does not exclude a later onset, another entrance or a different shift.

Control rotates the earlier 7,356-turn return and the corresponding earlier board through 180 degrees, then extends its periodic band. It detects that known block and its doubles, triples and quadruples. Those four hits represent one control, on a different background.

## Reproduction

Use Python 3.10+ and JDK 21 from the Motion64 directory of a checkout of this repository. No third-party modules are needed. Inputs.py regenerates the text inputs from the sibling ReturnChains directory in this repository. The linked upstream proof explains how the periodic band was obtained.

```text
python -B Inputs.py
javac Check.java MinSteps.java Speed.java Passage.java Variants.java Divert.java Control.java
java -Xmx128m Check witness240.txt
java -Xmx128m Control
java -Xmx128m Passage
java -Xmx128m Variants
java -Xmx128m Divert
```

To regenerate the witness, run the following in a separate copy of the directory. This overwrites witness240.txt.

```text
java -Xmx256m Speed 36 240
java -Xmx128m Check witness240.txt
```
