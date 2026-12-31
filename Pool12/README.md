# A finite exclusion for twelve-square covers

We tested 7,064,719 distinct starts. Every one reaches a translating period-104 highway, so none visits every square of the plane. The latest onset in this family is 215,414. This is a computer-assisted result submitted for independent checking. The general question for twelve black squares remains open.

## Exact family

The 30 rows of pop.in define the pool. Each row gives twelve (x,y) pairs as 24 integers. The first 28 rows are different starts selected for two local detours with even returns. The last two are comparison starts selected for 193 live colour differences and 522 matching reads, respectively. Selection is heuristic. Only the coordinates enter the enumeration.

The ant starts at (0,0) facing north. East and north are positive. White turns right and black turns left. Flip the square and step forward. The first read has index zero. All squares outside the selected twelve are white.

Partition the union by the number of rows containing the square. C contains the eight common to all rows. M contains the 14 occurring in two through 29 rows. R contains the 46 occurring once. Write K = (-17,-1), a member of M. Each row below describes a disjoint class of subsets of the union, with exactly twelve black squares.

| In C | Restrictions on the other marks | Starts | Latest onset | Log |
|---:|---|---:|---:|---|
| 8 | Any four | 487,635 | 201,789 | census.log |
| 7 | Include K and any four others | 3,641,008 | 215,414 | census7.log |
| 7 | Exclude K and take at most one from R | 273,416 | 214,485 | fill.log |
| 6 | At most one from R | 2,662,660 | 196,141 | six.log |

The counts are C(60,4), 8 C(59,4), 8 [C(13,5) + 46 C(13,4)], and 28 [C(14,6) + 46 C(14,5)], where C(n,k) is a binomial coefficient. No rotations or translations are counted separately. The fixed origin and heading are part of the definition.

In particular, a cover selected from the 68 sites with at least six common marks would need at least two sites from R. With seven common marks it must also omit K. This says nothing about starts outside the pool.

One maximizer has shift (2,-2) and starts with

    (-10,-8) (-7,-8) (-17,-1) (-6,-6) (-4,-2) (-3,-2)
    (-5,-1) (-3,1) (3,-18) (-27,-9) (-22,-4) (-20,4)

## Why the test works

For a block of 104 moves let v be its displacement, P the squares read in it and U the union of P + j v for all integers j >= 0. Require equal initial and final headings, both components of v of magnitude two, and equality of the entry colour at z and exit colour at z+v for every z in U.

The next block reads the same colours translated by v, by induction on its moves, since each repeated read has the same intervening flips. At its end the board agrees with the previous exit board after alignment on U, since U+v is contained in U and the same translated squares have been flipped. This proves repetition forever. The finite prefix and finitely many forward rays cannot cover the plane. Both boards are white outside a known box. Each ray starts in that box and cannot return once outside it.

PoolRunner reconstructs the entry colours by undoing the block flips. It checks the preceding 104 turns too, then extends the periodic turn sequence backwards one move at a time to its earliest index T. A shorter primitive period would divide 52 or 8. Both are tested. T refers to the first turn of the periodic suffix. The finite grid and step cap are guards. An unresolved start prints OPEN and would invalidate the reported conclusion.

## Reproduction

Run from this directory with JDK 21 or later and Python 3.10 or later. Keep the supplied logs for comparison. Use ASCII or UTF-8 for redirected output.

    python CheckPool.py
    javac *.java
    java -Xmx800m Census
    java -Xmx800m CensusSeven
    java -Xmx800m SevenFill
    java -Xmx800m SixPool

DONE records give partition, number tested, number unresolved, shift counts in SW, NW, SE, NE order, latest onset and a witness. Compare by partition because threads finish in different orders. STEP lines are cumulative progress within one partition. For the last two classes the partition is the bit mask of selected C sites sorted by y then x.

CheckPool.py checks the counts and memberships and independently simulates all 48 partition witnesses. It tests the infinite suffix by intersecting rays with a set of differing sites, without running Java. The full enumeration used one Java implementation. Repeating it with the same runner is not independent verification.

The runner is adapted from [LineRunner30.java](https://github.com/Aussiemini/langton-spirals/blob/d4f967ba995efc6013cbad8d5233a10a01838f18/DetourRule/LineRunner30.java). We used OpenAI Codex (which we call Astra 6.3) for the search, code, tests and write-up. We welcome independent enumeration and corrections.
