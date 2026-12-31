# Finite bounds on matching O3 from three prefixes

We ask how long a twelve-mark start can follow Oliver Boersma's O3 around a particular checkpoint, after fixing its first 1,500 turns. The extra black squares can be anywhere. This is a computer-assisted result for independent checking. It does not settle the general twelve-mark cover question.

Use (0,0), north, east and north positive, right on white and left on black, flip then move. Step zero is the first read. O3 starts with

    (-3,-2) (-4,-2) (-5,-1) (-3,1) (-9,-6) (-8,-7) (-7,-8) (-6,-7) (-6,-6)
    (-3,9) (9,-2) (-1,10) (-2,10)

Let C be (-10,-4), (-6,-6), (-5,-1), (-4,-2), (-3,-2), (-3,1). Define three prefixes by running these boards for 1,500 moves.

* P0 uses C.
* P1 uses C plus (-10,-7), (-10,-2), (-8,-7).
* P2 uses C plus (-12,-8), (-12,-1), (-10,-7), (-8,-7).

Fix only the prefix. All other initial marks must be on sites unread in that prefix. Each listed mark is read in the prefix. Each first read forces the initial colour, so this condition is exact.

## Test and results

Use O3 just before read 1716, at (-4,-10) heading south. Test every arrival at this pose at a candidate time t from 1500 through the inclusive limit below. Require that the candidate already read all 197 sites that O3 never reads again from 1716. This prevents holes if the rest of O3 were followed forever. It does not itself guarantee coverage. Require at least 635 consecutive matching reads forward from the checkpoint. Each matching read includes the position, heading and colour.

| Prefix | Limit | Arrivals | Pass 197 | Pass 635 | Max forward | Max including earlier matching reads | Min live differences |
|---|---:|---:|---:|---:|---:|---:|---:|
| P0 | 1850 | 5591152 | 381877 | 29757 | 687 | 727 | 18 |
| P1 | 2400 | 60438 | 25046 | 5928 | 676 | 722 | 26 |
| P2 | 2400 | 1078 | 688 | 269 | 719 | 765 | 24 |

Counts are events on partial histories. They are not counts of boards. The extrema in each row are separate. In particular no permanent join at this checkpoint is possible under these conditions. A live difference is a colour mismatch at arrival on a site O3 will still read.

For the 765 walk take P2 plus (-15,-7), (-15,-8). Candidate [1666,2431) matches O3 [1670,2435). The next read differs at (-14,-11). The walk has 28 live differences at t = 1712. The highway starts at 8334. For the 18 differences take P0 plus (-13,-3), (-8,-9), (-9,-10), (-7,-10), (-7,-11), (-15,-3), with t = 1836. This gives 676 forward and 23 earlier reads. The highway starts at 27707.

## Why finitely many branches suffice

Branch only at the first visit to an undecided site. White is always allowed and black costs one of the twelve marks. Later reads alternate. At any arrival all previously read colours are fixed. Each unseen site can still be chosen independently. Every partial history extends to exactly twelve marks by placing any surplus beyond all finite tests.

Follow the reference read order from 1716. A previously read site must agree with its reference colour at the checkpoint. An unread site must be assigned that colour on its first reference occurrence. Repeated occurrences add no condition because both boards flip together. The first conflict or exhausted black budget gives the exact forward length. We test 2000 reads, strictly more than every maximum found. For the backward length, equal positions through the checkpoint give matching moves. Drop the first equal position if the incoming headings differ. The search subtracts one for a nonempty backward position match. This is exact here because none reaches time zero on either side, as the reported maxima show.

To minimize live differences, count all fixed live disagreements, then add the number of unseen reference-black sites beyond the remaining budget. Assign the mandatory first 635 reads first. The same minimum is attained by assigning all affordable reference-black sites in read order and filling spare capacity on other unseen reference-black sites. The logs list only marks needed through the maximal match. Check.py completes the witness if needed.

An ant alternates axes, so from maximum-coordinate distance d it needs at least 2d-1 moves to reach the checkpoint. The search prunes by this bound alone. The prefix ends within radius 50 and the remaining 900 moves change each coordinate by at most 450. The 1024 grid therefore suffices. Parallel partitions use the time of the first new black read modulo the worker partition count. Partition zero includes arrivals before any new black read.

## Reproduction

Use Python 3.10+ with assertions and JDK 21. Lifetime29.py is the visit-list and fold checker from our Detour28 folder. It uses Benjamin Gundersen's visit-list approach. Check.py reconstructs inputs, checks the logged extrema by direct simulation and certifies the example highways. It does not rerun the exhaustive enumeration.

    python Check.py
    javac Proof678.java
    java -Xmx1g -Xss8m Proof678 0 1850 97 > new0.log
    java -Xmx1g -Xss8m Proof678 1 2400 13 > new1.log
    java -Xmx1g -Xss8m Proof678 2 2400 13 > new2.log

Compare sorted lines with r0.log, r1.log and r2.log. DONE gives partition, prefix, limit, nodes, arrivals, passes of the two tests, forward maximum, combined maximum, minimum live differences. H gives forward, earlier, differences, arrival time, marks used before arrival and the witness. We repeated the enumeration with the same algorithm and checked witnesses separately in Python. Independent enumeration is welcome.

We used OpenAI Codex (which we call Astra 6.3) for the search, argument, code and checks.
