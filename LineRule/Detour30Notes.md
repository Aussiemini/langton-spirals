# Recombining the marks of five plane covers and four detours

A finite search for twelve starting marks. Use the definitions of A, M, O1, O2, O3 and their common nine-mark core C in [Core8plus4](https://github.com/Aussiemini/langton-spirals/tree/d0dd6478456e2af883aea42bd3889b5100224eec/Core8plus4). The ant always starts at the origin facing north, even when using marks from a detour originally constructed with a different initial pose.

Let U be the union of the five reference sets (23 marks). The four detour groups are

- D3 = {(-4,-10), (-3,-10), (-3,-9)}
- D5 = {(2,7), (0,6), (1,7), (0,5), (1,6)}
- P1 = {(0,1), (-1,1)}
- P2 = {(-4,-6), (-5,-6)}

Write D for their union. D has size 12 and is disjoint from U. We searched the union of the following families, counting each distinct board once.

1. All 12-subsets of U union D keeping at least seven marks of C.
2. For each of the five references R, all 12-subsets of R union D.
3. All 12-subsets of U union D3, U union P1 and U union P2, including all 12-subsets of U alone.

4. All 12-subsets of U union D5 keeping at least six core squares.

This does not exhaust the 12-subsets of U union D. In particular, mixing different references and using D5 while dropping at least four core marks can lie outside this test. The counts can overlap earlier searches.

The disjoint partition by Java run is as follows.

| Run | Core count | Selection after removing previous cases | Distinct starts |
| --- | --- | --- | ---: |
| all | 7 to 9 | U union D | 2,505,230 |
| family | 0 to 6 | R union D for each R | 21,057,918 |
| base | 0 to 6 | U | 1,270,633 |
| detour3 | 0 to 6 | U union D3 | 8,138,629 |
| pairs | 0 to 6 | U union P1 or U union P2 | 7,510,118 |
| five | 6 | U union D5 | 1,993,320 |

Among 42,475,848 distinct starts, 42,475,847 have certified highways. The only exception is the known E = C union {(9,-2),(0,6),(4,1)}, which misses (-3,3) and (-2,9). Thus there are no covers in this search.

The board is assigned to the first pool that contains it. At core count c up to 6 the base and family runs are disjoint because 12-c is greater than four. In a group of m = 2 or 3 detour marks the overlap with one family pool has 4+m non-core positions. Two different family pools share at most two non-core reference marks, so adding the m detour positions still gives fewer than six. The overlaps for the five families are therefore disjoint at these core counts. Distinct detour groups intersect only in the base when added to U. For D5 at c=6, the four references other than M share the same two non-core marks and have otherwise disjoint additions. Their four overlaps with the family pools all include the same six-subsets from those two marks and D5. Subtract this common contribution three times from the sum of overlap counts. M shares none of these marks and D5 by itself has fewer than six. These facts give the count formulas in Detour30Audit.py. It uses full inclusion-exclusion between the five 25-mark pools for the family run.

The highway certificate is the one in Core8plus4. Across a 104-step block, the heading returns and the ant moves by a vector v with both components of absolute value two. Let B be the board at the start of the block, E the board at its end and Q the sites read during it. Check B(z) = E(z+v) on the union of Q + k v over k >= 0. It suffices to follow these rays out of the box containing both supports. The next block repeats shifted by v. The same equality persists because the flips correspond under translation, so induction gives a permanent highway. A finite prefix and a finite-width highway cannot cover the plane. An unsuccessful certificate search alone makes no conclusion.

## Replay

JDK 21 and Python 3.12. Include SplitCovers29.py from the linked project. Run with Python assertions enabled. Use a shell with UTF-8 output redirection, such as PowerShell 7.4 or later.

    javac Detour30.java
    java -Xmx300m Detour30 5 7 9 all > Detour30High.log
    java -Xmx300m Detour30 5 0 6 family > Detour30Family.log
    java -Xmx300m Detour30 5 0 6 base > Detour30Base.log
    java -Xmx300m Detour30 5 0 6 detour3 > Detour30Three.log
    java -Xmx300m Detour30 5 0 6 pairs > Detour30Pairs.log
    java -Xmx300m Detour30 5 6 6 five > Detour30Five.log
    python Detour30Audit.py

The Python script checks the row counts, tests each slowest witness using a different ray check, and invokes the existing ordered visit-list checker on the sole exception. Checking the remaining highway certificates requires the Java run.
