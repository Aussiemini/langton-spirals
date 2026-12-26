# Can the same moving square cause another return?

These are two conditional restrictions on the particular 13-return family in [README.md](README.md). Neither is a general upper bound on the number of returns. Both concern a new approach after the 7,356-turn return, with the distant end left unchanged. A different earlier route can change the answers.

Use $(u,w)=(y-x,x+y)$ in the original single-marker coordinates. An outward crossing increases u. All displacements in this note use these coordinates.

## The distant end after 13 returns

Use [core.py](core.py) first. Cut the anchor trajectory at time 1,640,000, with position $(280,172)$. Let B be its black set and A the final difference mask in the insertion proof, expressed in these coordinates. Write $v=(64,0)$. At the corresponding time $1640000+49452q$ the board is

$$B_q=B\oplus\bigoplus_{j=0}^{q-1}(A+jv).$$

[Approaches.py](Approaches.py) recomputes these sets. The smallest u in A is 1,158. The largest u in $A\oplus B\oplus(B+v)$ is 359. Thus $B_{q+1}$ agrees with $B_q+v$ for $u>359+64q$, and every board agrees with B in the band $384\le u<448$. By induction, above and including 384 we have q extra copies of this band followed by the translated original end. Subtract $qv$ to fix the distant end. The limiting board is B for $u\ge384$ and the band repeated indefinitely below 384. Its periodic part contains 4,984 black cells per band.

## Five particular approaches

Assume the next approach comes through the unchanged periodic part, repeating one of the five specified blocks in the outward direction. Assume its only edits near the distant end before reaching the chosen phase are the flips of earlier copies of that block. Equivalently, at the phase used by the checker the board for $u\ge-512$ must be the limiting board with those flips. Near-end edits further back are immaterial. This is the local model obtained when the approach starts arbitrarily far back and no other excursion precedes it there.

We use the 104, 116, 984 and 7,356 blocks from the anchor, and the 1,312 block at step 638,224 of base.txt with extra cell $(-420,414)$. Rotate a returning block through 180 degrees. The hypothesis includes cyclic phases since a designated phase recurs every period. It does not cover unrelated words of equal length.

| Block length | Candidate placements | Returns |
| --- | ---: | ---: |
| 104 | 20 | 0 |
| 116 | 3 | 0 |
| 984 | 0 | 0 |
| 1,312 | 0 | 0 |
| 7,356 | 0 | 0 |

For displacement $(d,0)$ the checker groups the block reads by $(u\bmod d,w)$. The greatest u in a class reaches a given cell in the earliest translated copy. Break ties by the first read in that copy. Its turn fixes the required colour before any copy arrives. All five d divide 64. Test every corresponding residue within 64, every longitudinal phase modulo d and each lane whose transverse extent intersects the board's transverse range. Incoming headings are vertical in physical coordinates on even w and horizontal on odd w. Outside this range the ordinary word continues over white forever and each other word requires black.

For every candidate the checker applies the odd flips from all earlier copies down to the guard and simulates forward. The first reach of the true nonperiodic end cannot precede the chosen phase because the blocks stay short of 384 in that frame. For the two surviving words the checker also checks a full initial period. It tests the final 104 moves by comparing the aligned boards on every future read ray, just as in the README. The search limits raise an error on an unresolved branch. Every simulated read has $u\ge-3$ and all future rays have nonnegative u increment, so truncation at -512 is harmless. Twelve exits have shift $(4,0)$, nine have $(0,-4)$ and two have $(0,4)$. None comes back.

## A restriction for arbitrary periodic words

Suppose an indefinitely repeating crossing travels on the 64-periodic substrate just described. Its pose recurs up to a nonzero longitudinal translation $(D,0)$, and each repeated block has the same turns. Take the underlying colour before this crossing at each cell to be that of the substrate. This includes the periodic middle of arbitrarily long identical crossings, away from both ends. There is no restriction on block length.

**If it reads any lane from 80 to 170 inclusive, then 64 divides D.** This concerns spatial displacement, not the number of turns. Even a long block with small displacement is subject to the restriction.

[Barrier.py](Barrier.py) gives the finite computation. Set $m=\gcd(|D|,64)$. D is even by lattice parity. For $m=2$ double the period and use the row for 4. For $m=64$ we make no exclusion.

| m | Forbidden w, inclusive |
| ---: | ---: |
| 4 | 44 to 199 |
| 8 | 46 to 196 |
| 16 | 46 to 190 |
| 32 | 80 to 170 |

Here is the reasoning behind the eliminations.

1. Project each read to $(u\bmod m,w)$. A particular cell is read only finitely often in the infinite translated pattern. Its first turn and those of all its translates by D coincide. The residues reached modulo 64 are precisely one class modulo m, so the substrate must be constant on that class. Delete all other vertices.
2. At a first read, the incoming axis is fixed by w parity. At least one of its two incoming directions must have both an available predecessor and an available successor for the forced first turn. Delete vertices failing that test. Later turns need not have the first colour.
3. In the remaining directed graph allow both turns on every visit, retaining only the axis constraint for edges. A projected period is a closed walk with total u increment D. It lies within one strongly connected component. If integer heights can be assigned so that every edge increment is the height difference, every closed walk in that component has zero increment. Delete such components.
4. Repeat until stable. The program uses the window $-200\le w\le242$. Outside neighbours are allowed in the first-turn test. Components touching the boundary are retained in the height test. On each side the boundary and its adjacent inner row are all white, remain available, and permit a two-step walk along the boundary changing u by either +2 or -2. Thus any excursion outside can be replaced in the projected graph by a path between its boundary residues. A crossing leaving the window must therefore belong inside it to a boundary component. No preservation of the replaced excursion's displacement is needed because those components are exempt.

The table lists exclusions only. Surviving vertices do not establish a feasible trajectory. A new crossing could avoid the central lanes, have displacement divisible by 64, or fall outside the periodic model.


### How much of a finite crossing suffices?

A sufficient condition is $64/m$ consecutive complete copies of the same block with the same entry heading and displacement $(D,0)$ per copy, provided the first reads specified below still see the undisturbed 64-periodic substrate. Count complete copies in the periodic middle, excluding any disturbed ends. For $m=2$, the 32 copies give 16 copies of the doubled block used above.

For each occupied class $(u\bmod |D|,w)$ in one block, choose the read furthest in the direction of travel (largest $u$ for positive $D$, smallest for negative $D$), breaking ties by earliest time. Its translate in each copy is a first read within the repeated segment. An earlier copy could reach the same square only from a position still further forward in the reference block. Assume these selected squares have their substrate colours at the start of the segment. The identical turns then witness all $64/m$ residues modulo 64 in the corresponding class modulo $m$. This supplies the first-read test. The closed walk and height tests use only one projected period. This is a sufficient length, with no claim of minimality.
