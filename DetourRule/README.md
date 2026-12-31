# When can one Langton detour replace another?

Research note for independent checking, 31 December 2026. We used OpenAI Codex (which we call Astra 6.3) for the analysis, code and tests. No priority claim. The twelve-square cover question remains open.

This addresses the question in [the discussion](https://github.com/nasqret/langton/issues/1) about [the 28-move example](https://github.com/Aussiemini/langton-spirals/tree/b470edb1940d1ced83b7fe1f0a72dfcee3a952ca/Detour28). Thanks to Payden Miller and Oliver Boersma for the reference starts, Benjamin Gundersen for the visit-list method and blueprint202609 for inspiring the combination of detours. We use the familiar alternating-colour condition on repeated visits. Our aim is a usable test for a proposed replacement.

East and north are positive. A pose consists of position and incoming heading. Read before moving, from time zero. White turns right, black turns left. Flip the site and step. A cover reads every site. Sets represent black sites. XOR means symmetric difference.

## Replacement rule

Fix an entry pose. A finite turn word determines a geometric path whether or not a board can realize it. Exclude the terminal pose from the reads.

* F(w) is the set of sites read, and O(w) is the subset read an odd number of times.
* C(w) assigns the colour of the first read to each site in F(w), with L black and R white.
* Reject a word unless successive reads at each site alternate. For the empty word the sets are empty and the pose is unchanged.

Suppose a reference board A realizes u. A second ant enters at the same pose on A XOR D. It can realize v and finish at the same pose as u **if and only if** v passes alternation, both geometric exits agree, and for every site z in F(v) its required colour C(v,z) equals the colour on A at z toggled if z belongs to D.

On the overlap F(u) intersect F(v), the colour on A is already C(u,z). Thus only F(v) minus F(u) can require extra board readings. No site outside the union matters to this local test. The new difference is

    D' = D XOR O(u) XOR O(v).

Proof. The first read at each site sees the entry colour. Every further read sees the opposite of the preceding one there. Induction on the steps gives exactly the prescribed path. Each odd count toggles its site at exit. This proves necessity, sufficiency and the formula.

For a common intervening segment, equality of the two walks holds exactly until the first read in D'. Thus the segment must avoid D', which stays unchanged during it. Apply the same test at the next substitution. Delays add as the sum of len(v) minus len(u). For an infinite common suffix the final difference must be avoided forever. A cover also needs every site missed by that suffix to be read in the new prefix. Matching poses alone proves neither statement.

For a reference cover with lifetime counts F and prefix counts V, the sites exhausted at the join are exactly the prefix sites with F(z)=V(z). Check that the final difference is a subset of these and that the new prefix includes all of them. This is how Examples.py uses the [fold argument](https://github.com/Aussiemini/langton-spirals/tree/69c0fa5deae56cf815614c40b1ca865320aa4745/Core8plus4).

## A 12-step transfer

At (0,0) facing south, suppose the original walk makes RRRLLLLRLLLL. Toggle the lower square {-1,0} x {-1,0} at entry. Then the replacement LLLLRLLLLRRR is possible exactly when (-1,-1) and (0,-1) are white on the original board. The other two sites of the lower square are already forced white by the original word. Both words return to the entry pose in 12 steps. The entire difference moves to {-1,0} x {1,2}. The delay is zero. Translate and rotate the statement with the pose. To place the lower square at time zero without changing an earlier prefix, that prefix must avoid the four sites.

## A test using only the X walk for the 28-move substitution

Initially X=(9,-2) is black and Y=(7,-6) white. Exchange them. Assume the following decomposition of the original walk and the indicated entry poses. P,Q,R are common stretches of arbitrary lengths subject to the avoidance tests below. W denotes the intended common future.

    original      P  A8  Q  A29  R      W
    replacement   P      Q  B61  R  B4  W

    A8   RRRLLLLR
    A29  LLRRRRLRLLLLRLRRRRLLLLRLRRRRL
    B61  RRLLLLRRLLRRRRLLRRLRRLRLLRRRRLLRLLRRRRLLRRRRLLRLRRRRLRLLLLRRR
    B4   LLLL

The deletions, replacements and insertions have net delay -8 + 32 + 4 = 28. For the specified decomposition these checks are necessary and sufficient.

1. P avoids X and Y. A8 begins at Y facing east and returns there. Deleting it leaves the four differences D1 below. Q must avoid them.
2. A29 begins at (7,-7) facing south. Just before it, on the original board, require white at (5,-5), (6,-7), (6,-4), (6,-3), (6,-2), (7,-2), (8,-3), and black at (7,-3), (8,-2). Replacing A29 by B61 leaves D2. R must avoid D2.
3. The original pose just after R is (9,-3) facing north. At this time require black at (8,-3), (8,-4), (9,-4) on the original board. Inserting B4 leaves D3. W must avoid D3.

    D1 = {(5,-7),(5,-6),(7,-7),(9,-2)}
    D2 = {(5,-6),(5,-5),(6,-7),(6,-5),(6,-4),(6,-2),(7,-7),(7,-4),(7,-3),(9,-3)}
    D3 = D2 minus {(9,-3)} plus {(8,-3),(8,-4),(9,-4)}

Why nine plus three tests? The 61-step word uses 12 sites outside the 29-step word. A8 and the avoidance of D1 already force (5,-7) and (5,-6) white and X black. The last loop uses four sites. A29 leaves (9,-3) white on the original board and R cannot touch it. The remaining three must be black. These are twelve timed tests on eleven distinct sites, with (8,-3) tested twice. They need not be initial colours. A trace suffices by taking the last read before the test and reversing its colour, or using the initial colour if no earlier read exists. No minimality is asserted.

## Combining the rules on actual covers

    C = {(-3,-2),(-4,-2),(-5,-1),(-3,1),(-9,-6),(-8,-7),(-7,-8),(-6,-7),(-6,-6)}
    B = C union {(-4,8),(2,9),(-2,8)}
    H = C union {(-3,9),(-1,10),(-2,10)}
    S = {(-6,10),(-6,11),(-5,10),(-5,11)}

Start north at (0,0). Use B or H, one of X and Y, and S. This gives four 17-mark covers. The following indices are before the specified reads.

| Base | 12-step transfer on X / Y | 28-move pair resumes on X / Y | First effect after transfer relative to no S, X / Y |
|---|---|---|---|
| B | 3017 / 3041 | 3730 / 3758 | 4046 / 4074 |
| H | 3057 / 3081 | 3770 / 3798 | 4066 / 4094 |

The local transfer occurs in R at (-5,10) facing west. It moves S to {-4,-3} x {10,11}. At this stage the delay between X and Y is 24, rising to 28 after B4. The two enlarged walks of each pair agree forever after resuming. Each enlarged walk does eventually depart from its own unmodified walk. These are different comparisons.

## Reproduce

Run with Python 3 and assertions enabled. All dependencies are included.

* python Rule.py derives the sets and colours by walking the displayed words. For each replacement it exhausts the free local input colours, including 4096 assignments for the 61-step block, and rejects incompatible examples.
* python Examples.py checks 16 pairs from two backgrounds with subsets of earlier detours. The X prefix and the reference lifetime counts certify each prediction before replaying Y. The pairs are related examples, not independent discoveries.
* python Together.py also checks the four 17-mark starts separately by the fold. It verifies the permanent X/Y joins via the exhausted sites of each enlarged X cover. The 100000-read comparison is an additional finite check.
* python Scan.py tests 23 occurrences of the local rule found in three prefixes of length 12000 with initially white untouched input squares. Each line lists time, position, heading and first later contact with the output difference. It looks up to time 35999 for that contact. G is a twelve-mark trial, not a cover.
* With JDK 21 run javac Twelve.java LineRunner30.java then java Twelve. All 20943 distinct twelve-mark subsets of the four enlarged starts reached a period-104 highway by the translated-board test. This excludes only those subsets.
