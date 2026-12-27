# Can twelve marks cover the plane near Miller's thirteen?

**Proposed computer-assisted result, open for independent review.** With all initial black squares in the inclusive box [-10,10]^2, a start of at most twelve that covers the plane can share at most nine marks with the following [13-square cover by Payden Miller](https://github.com/LiftoffLumberjack/langtons-ant-verification/tree/main/Thirteen).

    (-3,-2) (-4,-2) (-5,-1) (-3,1) (-9,-6) (-8,-7) (-7,-8)
    (-6,-7) (-6,-6) (4,1) (-4,8) (2,9) (-2,8)

The ant starts at (0,0) facing north, x east and y north. Read before moving, starting at time zero. Turn left on black, right on white, flip and advance. Only the initial marks are confined to the box. The walk takes place on the infinite grid. Overlap uses the displayed coordinates with no change of pose.

## What survived the highway test?

Of 26,290,277 starts, 26,290,263 reach a permanent period-104 highway. **All 14 others miss exactly (-3,3) and (-2,9).** One is [Miller's eleven-square S](https://github.com/nasqret/langton/issues/1#issuecomment-8112482108), the first ten marks above plus (0,6). The other thirteen are S with one of these additions.

    (-9,6) (-7,-9) (-5,-8) (-5,2) (-4,10) (-3,3) (-2,9)
    (0,-9) (3,1) (5,-4) (9,-2) (10,-2) (10,8)

Two additions are themselves never read. All eleven other additions are read. This leaves open starts with less overlap or marks outside the box, including the general twelve-square question.

## Reproduce

Use JDK 21 and Python 3.10 or newer with assertions enabled. No dependencies. For a short check use the supplied box.log and run Proof.py and Replay. To repeat the full enumeration, use a terminal with UTF-8 output redirection, e.g. bash or PowerShell 7.4+.

    javac Cover.java Rest.java Fewer.java Replay.java
    java -Xmx256m Cover -10 -10 21 > box.log
    java Rest
    java Fewer
    python Proof.py
    java Replay

For h retained marks and j new ones there are C(13,h) times C(428,j) choices. The three programs partition the starts as follows.

| Program | (h,j) | Starts | Outside highway certificate | Latest highway onset |
|---|---|---:|---:|---:|
| Cover | (10,2) | 26,134,108 | 13 | 213,473 |
| Rest | (11,1), (12,0) | 33,397 | 0 | 109,790 |
| Fewer | (10,0), (10,1), (11,0) | 122,772 | 1 | 189,852 |

The 13 OPEN rows of box.log are resolved by Proof.py together with S. Replay checks the 14 walks separately for six million steps each in the central 801 by 801 square. That finite replay alone does not prove permanence.

## Why the certificates extend to infinity

**Highways.** A block of 104 reads G repeats the heading with diagonal displacement v. Let B and E be the boards before and after the block. The checker recovers B from E by flip parity and tests B(z) = E(z+v) for each z in the union of G+jv over j >= 0. The bounding square includes every initial mark and every read so far. Each ray leaving it stays outside on white cells. The next block therefore repeats translated by v. Since the union contains its own translate, the same comparison propagates by induction. A finite prefix and a strip cannot cover the plane. Comparing earlier turns at lag 104 gives the onset.

**Spirals.** Proof.py adapts our Langton9.py implementation of Benjamin Gundersen's ordered visit-list method. At the first eastward heading on (33,6), extract a double lap of 5,176 turns. Each of twelve segments has a repeated 32-turn word followed by a fixed connector. In double lap m add k*m copies to each run, with k given in the code. Copies restore the heading and advance four units on one axis. The total length grows by 512 per double lap. Successive starting positions move by (4,0), as do the endpoints, so the laps join.

Fold a coordinate below its interval by adding four, one above it by subtracting four, and keep the rest fixed. Use half-open intervals [-20,10) and [-16,16) for x and y. Call the map F. The function geometry checks that the ordered turns at z in lap m+1 equal those at F(z) in lap m. In each of nine sectors F(z)=z-s. Translate the earlier segment by s and match its run copies to the later ones by an index offset q. Unmatched ends and connectors outside the sector are excluded by a coordinate inequality that persists for every m because of the sign of its velocity. Matched copies preserve order. This argument concerns proposed walks before checking the colours.

Thus the proposed lifetime list is the prefix followed by lap-zero lists at z, F(z), F(F(z)), and so on. The fixed rectangle has no lap-zero reads. Through maximum-coordinate radius 46 the checker verifies every first colour, alternation, and the two empty lists. Outside this box the radius falls by four per fold. Neither point has prefix reads or initial black colour, and the outer point has no lap-zero reads. The histories agree, reducing the exterior to radii 43 through 46, where all lists are nonempty. Induction in time now gives the actual walk.

Aussiemini directed this investigation. Astra 6.3 (our nickname for the OpenAI Codex assistant) developed the checks, ran them and wrote this note. No claim of priority or formal verification.
