# A modulo-four rule for Langton's ant and later joins to five covers

Research draft for independent checking, 29 December 2026. We used OpenAI Codex (which we call Astra 6.3) for the proofs, code and tests. These are internal checks. No claim of priority. The twelve-mark cover problem remains open.

The common conventions and the five reference starts are those of [Core8plus4](https://github.com/Aussiemini/langton-spirals/tree/d0dd6478456e2af883aea42bd3889b5100224eec/Core8plus4). Read before moving. A white read turns right and becomes black. A black read turns left and becomes white. Initially face north at (0,0). East and north are positive. A cover reads every square of the infinite plane. Use the earlier ordered visit-list argument in SplitCovers29.py for the five reference covers, with credit to Benjamin Gundersen for this method.

## What the search excludes

Let C be the nine squares in the first line below. Each row after that lists four additions, giving one reference.

    C   (-3,-2) (-4,-2) (-5,-1) (-3,1) (-9,-6) (-8,-7) (-7,-8) (-6,-7) (-6,-6)
    A   (-3,9) (9,-2) (-1,14) (-1,15)
    M   (4,1) (-4,8) (2,9) (-2,8)
    O1  (-3,9) (9,-2) (2,14) (1,15)
    O2  (-3,9) (9,-2) (1,14) (-3,14)
    O3  (-3,9) (9,-2) (-1,10) (-2,10)

A permanent join at reference index J means the same position and heading before read J and then the same entire infinite walk. The arriving ant can take arbitrarily many moves. An earlier permanent join would also reach the indicated checkpoint.

Each entry is an inclusive index through which no such join is possible from a twelve-mark start of the indicated kind. New marks may be anywhere outside C. Positions are in the displayed reference frame.

| Reference | Exactly 8 of C and 4 new | All 9 of C and 3 new |
| --- | ---: | ---: |
| Aussiemini A | 2990 | 3997 |
| Payden Miller M | 1308 | 1308 |
| Oliver Boersma O1 | 2990 | 3997 |
| Oliver Boersma O2 | 2990 | 3997 |
| Oliver Boersma O3 | 1365 | 2990 |

O3 also reaches 2990 in the 8+4 case when the omitted square is (-3,-2). Later joins, other alignments, fewer common marks and other spirals remain possible. The separate Detour30Notes.md gives a finite test of 42,475,848 distinct boards. Counts in those experiments may overlap this search and must not be added.

## A local conservation law

Let s(x,y) = (-1)^(x+y). Give a black cell weight s and a white cell weight zero. On a row or column, call the total weight its score. Number the headings N,E,S,W by h = 0,1,2,3. At pose (x,y,h) put

    R_r = h [y=r] + 2 [y>r]
    C_c = (1-h) [x=c] + 2 [x>c].

For every row r its score minus R_r is conserved modulo four. For every column c its score minus C_c is conserved modulo four.

Proof. The parity of h is that of x+y, since both change at every move. Write e=1 for right and e=-1 for left. The change of score on both departure lines is (-1)^h e. A line containing neither endpoint has no potential change. For a vertical move the new heading is 0 or 2, so the arrival row's potential after arrival equals its value just before arrival. On the departure row the old value was h and the new value is 2 for north and 0 for south. Writing h' for the new heading, the change is 2-h'-h = -e modulo four since h is odd. The column is unchanged in location, giving -e directly. For a horizontal move the row potential changes by e. The arrival column is unchanged in potential because its new heading is 1 or 3. The departure column changes by 2-(1-h')-(1-h)=h'+h = e modulo four since h is even. This proves the rule. Invent30.py checks the eight one-step cases, the legal words through length 16 and all five walks through step 1500.

The modulus is sharp. The legal closed word 0010010100100101 (white 0, black 1) returns to the same pose but changes one row score and one column score by exactly four. RowAudit30.py gives the six initial black marks and all the reads.

More generally suppose weights w(x,y) in an abelian group make the change in the sum of weights of black sites depend only on the two endpoint poses, for all finite boards and all starting locations. The closed four-white walk forces the sum of w on every unit square to vanish. Thus a(x,y) = s(x,y) w(x,y) has zero mixed difference, so a(x,y) = u(x) + v(y), by telescoping. Translate the sixteen-step example. Its only nonzero signed changes are 4 on one row and 4 on one column. This forces 4a(x,y)=0 for every pair of coordinates. Taking u(x)=a(x,0) and v(y)=a(0,y)-a(0,0) shows that both functions have values killed by four. Conversely all such weights work by the line rule, with an overall sign adjustment if the initial heading and initial square have opposite parities. This classification concerns additive weights valid at all starting locations.

## Using the rule forward

For each reference, mark as free the squares read before J and not read from J through 99,999. Every other colour at J is forced for a permanent join. Indeed the next read fixes the colour, and a square outside the prefix must eventually be read because the reference is a cover. A longer observation can only remove free squares.

Ignore every row and column meeting the free set. On every remaining line the initial scores must agree modulo four, by the common endpoint poses. The new marks therefore owe the score of the four reference additions plus that of any omitted core mark. A residue 0, 1, 2 or 3 costs at least 0, 1, 2 or 1 further marks on its line. Sum costs separately by axis. If either exceeds the remaining budget the branch is impossible.

For the A, M, O1 and O2 tests at 2990 or 1308 the row cost starts at three. For the A, O1 and O2 tests at 3997 it starts at two with three marks left. Thus a previously unused constrained row of zero residue cannot receive a mark, because it would need at least two. The other rows lie in an explicit finite band. No bound on the columns is assumed.

LineSearch30 explores the new marks in their order of first read. With only the earlier marks present, all moves until the next such read are forced. Verify a highway for the current partial board. Visit every possible next first-read site on its finite prefix and on its whole highway inside the band. The latter is a finite list because the vertical component of the shift is nonzero. Branch on eligible sites and recompute. If the remaining additions are never read, the certified highway itself rules out a permanent join. Every completed leaf also has a highway. See Detour30Notes.md for the certificate. An OPEN line, an exception or missing completion would invalidate that part of the search.

As a separate reverse experiment, ModReverse30 uses the same scores on whole checkpoint assignments. For a checkpoint colour change D, the signed requirements on initial additions are the four reference marks plus the omitted core square plus the signed change D. Each toggled site contributes s for a new black and -s for a removed black. Only finished lines are charged during enumeration. The ordinary black count minus h is constant modulo four, so D must also change the black count by -1 modulo four. At O3 step 420 this reduces the 5,807,936 earlier parity survivors to 86,226. At step 506 it keeps 3,119,827 out of 2^36 possible assignments. Reversing them with Later29 gives minimum 16 in both tests. The stronger forward exclusions above do not depend on these reverse runs.


## The O3 case

At both O3 cutoffs, the only nonzero requirements on constrained lines are -1 in column 9 and +1 in row 9. All coordinates of free sites lie in [-15,15]. FastCross30 uses both axes, scanning the union of the two strips through that box, extended by the lines of earlier placements. If one addition remains and both axes have cost one, the two odd lines determine its position uniquely. The program checks its sign and rules out occupied or forbidden positions. The extra case to justify is a first read of a remote corner with both coordinates outside [-15,15] and both lines still balanced.

Write that corner as (X,Y). Its row and column must each contain two extra marks, since four in one leaves none for the other. The two arms (a,Y) and (X,b) both have sign opposite to the corner. Neither a nor b can be remote. Otherwise the fourth mark would be needed to balance that line and there would be no mark on the required line of index 9 on that axis. The fourth mark must likewise be near in both axes. Each required line needs an odd number of marks. The arms have equal signs, so cannot supply both required lines. A single mark (9,9) cannot supply both distinct signs either. Thus exactly one arm supplies a required line, and the fourth mark supplies the other. In particular 9+3 needs no remote corner case.

* If X is even, Y is even, the arms are (9,Y) and (X,b) for odd b other than 9. The fourth mark is (c,9) for odd c other than 9.
* If X is odd, Y is even, the arms are (a,Y) and (X,9) for even a. The fourth mark is (9,d) for even d.

These are all possibilities by the signs. If an arm is read first, the previously placed arm still has unbalanced score on its far line when the corner is first read. FastCross30 therefore includes that case. Otherwise pre-place the fourth mark regardless of its read time and consider the first read of the corner on the resulting nine-mark base.

CornerRays30 checks all 270 bases from nine omissions and 30 possible fourth marks. Cut each certified highway 80 periods after onset. For every eligible corner read earlier try all the stated arms. The 115,153 finite cases give 1,727,295 full trials, all highways. Later first reads lie on the checked disjoint rays of 22 new sites per period, by the prefix and head tests from Core8plus4. The shift has even coordinates, leaving 1,485 eligible rays.

For a head p, move it by n copies of the highway shift v, n >= 0. The coupled walk executes n extra highway blocks before the disturbance. In the frame moved back by nv, the board difference is the XOR of n translates of D by -jv for 0 <= j < n. Here D is the original board at the cut XOR the board one period later moved back by v, before adding the corner. This telescopes. The anchor path remains valid while it avoids the difference rays. At an insertion of shift s in the difference direction, let B and E be the anchor boards before and after its 104 steps. The block restores the heading. Taking one copy and aligning by -s consumes one incoming term, leaving generator B XOR shift(-s,E XOR D) in direction -s. The incoming rays miss the block. The outgoing rays also miss it by checking the recursive suffix from the same block. Induction permits n extra copies. Final ray intersections are checked as in Core8plus4.

We must also avoid both possible arms after reaching the corner. Reflect axes separately so v becomes (2,2), with p=(P,Q) now positive. For each anchor read (u,w) the moved read is (u+2k,w+2k) with k=n before a return, k=0 after a return, alternating thereafter, and 0<=k<=n inside insertions. For a vertical arm we would need u+2k=P+2n and |w+2k|<=15. For k=n this requires u=P and w<=15. For k=0 it requires u>=P and |w|<=15. Inside insertions it requires u>=P and w<=15. The horizontal test swaps the axes. The final highway is handled by solving for the period index when k=n, or scanning until the other coordinate has permanently left the band when k=0. A prior arm read would already put us in the other case. These checks pass without further insertions on 1,483 rays and with two further insertions on two rays. TestArms30.py directly replays those two at n=0,1,17,100.

## Replay

Use JDK 21 and Python 3.12 with assertions enabled. Run separately, with UTF-8 redirection. CPU use is substantial. Counts and maxima should agree, while timings, execution order, ties and progress messages can vary. All needed sources are included. For the finite detour search use Detour30Notes.md.

    javac Later29.java LineRunner30.java LineSearch30.java KeepNine30.java FastCross30.java CornerRays30.java ModReverse30.java
    python SplitCovers29.py
    python Invent30.py
    python RowAudit30.py
    java -Xmx950m LineSearch30 14 0 2990 2 2990 3 2990 1 1308 > lineSearch30.log
    java -Xmx520m KeepNine30 > keepNine30.log
    java -Xmx650m FastCross30 9 0 0 2990 > fastCross30_0.log
    java -Xmx540m FastCross30 6 9 9 2990 > testFastCross30.log
    java -Xmx1050m FastCross30 16 1 8 1365 > fastCross30_1365.log
    java -Xmx740m CornerRays30 80 6 full > cornerRays30.log
    java -Xmx550m ModReverse30 9 4 26 4 36 > modReverse30.log
    python TestArms30.py
    python LineAudit30.py

Omission numbers are zero-based in C. 9 means none. LineAudit30.py checks the line constraints, the case split and the slowest saved witnesses. It does not rerun the Java enumeration. The corner log included here predates adding the two insertion detail printouts, which the verifier ignores. All results await independent review.
