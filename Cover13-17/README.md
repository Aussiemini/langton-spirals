# A thirteen-square cover with a maximum of seventeen visits

Aussiemini ? 28 December 2026 ? proposed computer-assisted result

The ant starts at (0,0) facing north. Positive x is east and positive y is north.
At step zero and before each subsequent move, it reads its current cell,
turns right on white or left on black, flips the colour, then moves one unit.
Only the thirteen cells in A start black. No interventions occur.

    A = {(-3,-2), (-4,-2), (-5,-1), (-3,1), (-9,-6), (-8,-7),
         (-7,-8), (-6,-7), (-6,-6), (-3,9), (9,-2), (-1,14), (-1,15)}

**Claim.** Every cell of the integer plane is visited between 1 and 17 times.
Exactly (1,0) and (3,-2) receive 17 visits. The origin receives 15.

Deleting (-1,14) gives the twelve-cell candidate we started from. The first
5,205 moves agree. At step 5,205 the thirteen-cell ant turns left at (-1,14).
This delays the first read of (-1,15) from 5,206 to 7,498. The earlier
experiment that flipped four colours in mid-walk is unnecessary for A.

## Reproduction

Use Python 3.11 or newer with assertions enabled. Both scripts use only the
standard library. The second uses separately written code and explicit run
offsets. They are two checks by AI agents in the same project. External review
is still needed.

    python Check.py
    python Crosscheck.py

The optional searches use JDK 21. Run them in the directory containing the
source files. The last command does the most work.

    javac WallThirteen.java Neighbourhood.java WallDouble.java
    java -Xmx960m WallThirteen
    java -Xmx960m -Djava.util.concurrent.ForkJoinPool.common.parallelism=8 Neighbourhood
    java -Xmx1200m WallDouble

In PowerShell put the entire -D argument in double quotes.

## Infinite cover argument

We use the ordered visit-list method for growing spirals. All time intervals
are half open. The prefix ends after 24,409 moves, at (33,6) facing east.
The first double lap consists of 5,224 moves and ends at (37,6) facing east.

1. **Propose a walk.** Divide the double lap into fourteen runs of a 32-turn
   block, each followed by a connector. The block can differ from run to run.
   Check.py derives the plan from the turn string. Crosscheck.py gives the
   offsets explicitly. For each run, a copies become a + k m copies in double
   lap m, starting at m = 0. The fourth and eleventh runs have k = 2, the
   others k = 1. The connectors retain their own turn words. Each block
   restores the heading and displaces the ant by a vector D of length four
   along one axis. The total growth is 512 moves per double lap. The start
   and end of each lap advance by (4,0) per lap.
2. **Fold the proposed visits.** For x use the interval [-20,18), for y
   [-16,16). Each coordinate below its interval gains 4, each coordinate
   above or at its upper end loses 4, and the rest stay fixed. Call this F.
   In each of the nine sectors let s be the constant vector z - F(z).
   The programs compare lap m translated by s with lap m+1 within that
   sector, before making any assumption about the colours of later laps.
3. **Verify the comparison for all m.** A run starts with velocity u per
   lap and ends with velocity v = u + k D. The initial velocity is (4,0).
   In a sector, the copy offset q must solve s = u + q D in both coordinates.
   If the transverse coordinate disagrees, both runs must miss the sector.
   Otherwise only the unmatched ends remain. At the beginning the unpaired
   copies move with u, and at the end they move with v. For each such read
   the checker finds a coordinate outside the sector whose velocity keeps
   it outside. Connectors translate rigidly with v and are checked in the
   same way. Matched copies occur in order. Thus if W_m(z) is the word of
   proposed colours read at z in double lap m, W_(m+1)(z) = W_m(F(z)).
4. **Check colours and coverage.** At each z concatenate the prefix list,
   W_0(z), W_0(F(z)), and so on. Each orbit reaches a fixed point and W_0
   is empty there. For all 8,649 cells of maximum-coordinate radius at most
   46 the list is nonempty, begins with the initial colour and alternates.
   Outside radius 46 the fold lowers the radius by four. There is no prefix
   read at either point and no first-lap read at the outer one. Both start
   white. The entire list therefore agrees with that of the folded point.
   Induction proves the colour test and coverage everywhere. Induction on
   time now shows the proposed walk is the real walk. The outer four rings
   have maximum count 12, so no exterior cell attains 17.

## Distinction from Payden Miller's thirteen

Miller's start M, as used in both programs, shares the first nine cells of
A and adds (4,1), (-4,8), (2,9), (-2,8). The same check gives a maximum of
12 visits and 8 at the origin for M. The difference persists far from the
start. For every j >= 0 the following counts follow by folding from y = 43.

| Cell | A | M |
| --- | ---: | ---: |
| (2,43+4j) | 7 | 2 |
| (3,43+4j) | 9 | 3 |

Thus the walks cannot have identical tails in these coordinates, even with
a time offset. Infinitely many visit counts differ and two finite prefixes
can affect only finitely many cells.

## Search for twelve

* **Eleven shared cells, no radius bound.** WallThirteen.java checks all
  78 eleven-cell subsets of A, each with a twelfth cell anywhere else on
  the plane. Every such start reaches a translating period-104 highway,
  including the thirteen single deletions from A. Each highway misses
  infinitely many cells. The checks use 148,921 finite additions and 1,716
  infinite rays. These are counts of tests, with possible repetitions.
* **Ten shared cells in a box.** Among twelve-cell starts contained in
  [-13,13]^2 with exactly ten cells of A, Neighbourhood.java checks
  11 times C(718,2) = 2,831,433 cases. There are 2,831,432 highway
  certificates. The remaining case E is the first nine cells of A with
  (9,-2), (4,1), (0,6). Check.py verifies its two holes (-3,3) and (-2,9)
  with a separate plan from step 54,241, lap length 7,736, x interval
  [-20,10), y interval [-16,16) and radius 66. Consequently a twelve-cell
  cover in this box shares at most nine cells with A.
* **Two additions to the original core.** C consists of the first ten
  cells of A in the displayed order. For C plus two distinct new cells,
  allow the first anywhere in [-20,20]^2 or anywhere read by C alone before
  step 18,824, and the second anywhere else on the plane. WallDouble.java
  checks 2,443 choices of the first, 8,237,789 finite tests of the second
  and 53,746 infinite rays. All lead to highways. The order of addition
  does not matter. This leaves open pairs lying entirely outside the
  specified region.

The Java checks use equality of the board on all forward translates of
the cells read in one period. The comments in WallThirteen.java give
the ray partition and the induction for insertions. A run that only
repeats for a long time is insufficient. The finite search skips E
explicitly for the Python proof. A failed certificate on any other
case stops the check.

## Scope and credits

No claim of priority, minimality or a twelve-cell solution. No Lean
formalization of A is claimed. OpenAI Codex assisted with the search,
the programs, the proof and this note.

* [Project discussion](https://github.com/nasqret/langton/issues/1) and
  [cover problem](https://nasqret.github.io/langton/#open-cover). Payden
  Miller's cover and the offroad-ant family motivated this search.
* The ordered visit-list argument follows Benjamin Gundersen. Maren
  Ellwood's [wall-memory work](https://github.com/hggy6frdch-hue/langton-wall-memory)
  motivated testing which colour changes matter. The proof here checks
  the geometry directly.
* [Aussiemini/langton-spirals](https://github.com/Aussiemini/langton-spirals)
  supplies the earlier visit and highway programs. The ray and insertion
  argument follows [Baris Ari](https://github.com/barislabs/langtons-ant-highway-certificates/blob/main/extension/Far.md)
  and Hao Ke.

