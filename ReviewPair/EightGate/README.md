# Two arbitrary sites and eight reference spirals

The 678, 722 and 765 walks suggest the following common search family. The starting pose is (0,0) facing north. Coordinates increase east and north. Read before moving, counting from zero. White turns right, black left. Flip, then step. All sites other than the twelve selected ones are white.

Keep all six sites C and choose four distinct sites from E. Add two more distinct black sites anywhere outside the selected ten, possibly in the rest of E. There are 1365 bases. Equivalently, keep C and at least four of E. No initial segment of the walk is prescribed.

    C = (-10,-4) (-6,-6) (-5,-1) (-4,-2) (-3,-2) (-3,1)
    E = (-15,-8) (-15,-7) (-15,-3) (-14,-4) (-14,-3)
        (-14,-2) (-13,-4) (-13,-3) (-12,-9) (-12,-8)
        (-12,-1) (-10,-7) (-10,-2) (-9,-10) (-8,-7)

## Claim for independent checking

No such start can permanently join any reference below at or before its indicated reference step J. Candidate arrival time is unrestricted. A permanent join means same site and heading and identical infinite continuation in these coordinates. The statement allows later joins and does not rule out other spirals.

Each reference uses the common nine sites

    (-3,-2) (-4,-2) (-5,-1) (-3,1) (-9,-6) (-8,-7) (-7,-8) (-6,-7) (-6,-6)

and four additional sites as follows. Put X=(9,-2), Y=(7,-6), B={(-4,8),(2,9),(-2,8)}, H={(-3,9),(-1,10),(-2,10)}.

| Reference | Extra sites | J | Line | Required signed sum mod 4 | Allowed coordinate band for both additions |
|---|---|---:|---|---:|---|
| A | (-3,9), X, (-1,14), (-1,15) | 7411 | y=15 | 1 | -19 to 18 |
| M | B and (4,1) | 2862 | y=9 | -1 | -15 to 10 |
| O1 | (-3,9), X, (2,14), (1,15) | 7407 | y=15 | 1 | -19 to 18 |
| O2 | (-3,9), X, (1,14), (-3,14) | 3997 | y=14 | 2 | exactly 14 |
| O3 | H and X | 3709 | x=9 | -1 | -19 to 10 |
| BX | B and X | 3669 | x=9 | -1 | -19 to 10 |
| BY | B and Y | 2950 | y=9 | -1 | -15 to 10 |
| HY | H and Y | 3014 | y=9 | 1 | -15 to 10 |

## Reduction to four line tests

An earlier permanent join also yields a join at J. Colour differences there are confined to D, the sites never read from J onward. Eight.py uses the visit-list fold in Lifetime29.py to check coverage of each reference and identify D from lifetime counts. No site in D lies on the indicated line. In fact read J is the last reference visit to its site on that line, so the line test itself expires one step later. This does not imply a join then.

Give each black site weight (-1)^(x+y). For a row r subtract h[y=r]+2[y>r] from its sum, and for column c subtract (1-h)[x=c]+2[x>c], using headings N,E,S,W numbered 0,1,2,3. The results are invariant modulo 4. This can be checked on a single move using h=x+y modulo 2. See the earlier LineRule note, and prior work by Atharva Jillhewar, Hao Ke and Payden Miller. The initial poses agree, as do the poses at a join, hence the initial scores agree on every line avoiding D.

None of the ten fixed sites is on the indicated line. An odd residue forces exactly one addition there with the stated sign. Residue 2 forces both there with equal signs. In the odd case a solitary addition beyond the band is impossible since that parallel line contains no reference mark, fixed mark or site of D. Hence both additions lie in the band, with their other coordinate still unbounded. The code takes the union of the tests, allowing either parity on row 9 because both signs occur.

## Why a finite search works

Run the ten marks alone. The first of the two additions ever encountered must be on this path at a first read in the union of the bands. Branch there, rerun with eleven marks, and do the same for the second, requiring its first read to be strictly later and the pair to satisfy at least one line test. If an addition is never read the current path already decides the outcome. The branch counts include repeated boards across bases.

Every simulated walk must certify a period-104 highway. PoolRunner compares headings, translations and turn blocks. It undoes the last block's flips to compare entry and exit colours on the whole set of nonnegative translates of every read in that block. Outside the touched box the colours are white. This proves repetition by induction. Both shift coordinates have magnitude two. Scan all transient reads and translated blocks until both coordinates of every read are beyond 19 in the direction of travel. No later read can lie in any band. OPEN or a grid exception invalidates the run. A highway cannot permanently follow a reference that covers the plane.

## Reproduction

Use Python 3.10+ with assertions and JDK 21. First run python Eight.py. Then compile and run the search.

    javac PoolRunner.java Gates.java
    java -Xmx1200m Gates > rerun.log
    python Audit.py

Compare sorted rerun.log and gates.log. DONE records give slot, counts for 10, 11 and 12 marks, greatest coordinate magnitude of a branched site, latest onset and a witness. Audit.py checks the supplied log and independently replays each slot maximum. It does not re-enumerate the branches.

M is Payden Miller's start, O1 through O3 are Oliver Boersma's. See Core8plus4 and Detour28 for A, BX, BY and HY. The visit-list method is due to Benjamin Gundersen. We used OpenAI Codex (which we call Astra 6.3) for the search, code and write-up. We welcome independent checks and corrections.

For an independent check of the first tier, run python FirstTier.py and compare its output to first.log. It uses complex coordinates and sets. It accepts a repeated block only if every colour difference between the block entry and the translated-back exit lies strictly behind the entire block in projection onto its shift. Repeat by induction. For each block site solve the two strip inequalities for integer multiples of the shift and unite the resulting sites with the transient reads, excluding the ten initial marks. Audit.py compares these 60 counts against the Java run. This extra check does not enumerate the second additions.

## Run notes

The first run finished slots 0 through 30 before running out of heap while allocating queued jobs. The remaining slots 31 through 59 used the same search code with job allocation moved inside each worker. The optional argument to Gates is the first slot to run. Omit it to regenerate all 60. The supplied gates.log combines the two batches. The first Python draft subtracted ten even when some initial marks were never read. FirstTier.py now takes the set difference, removing only marks actually in the read set.

Run python Signs.py to test the one-step conservation identity and the pair predicates. For the identity, translation reduces the starting point to (h mod 2, 0) and each line to its offset from that point. More distant lines have no change. For the pair predicates, only the line coordinate and the parity of the other coordinate matter. All values outside the displayed bands are rejected.

## Observed counts

The completed run certified highways for all 1,365 base runs, 1,437,588 first additions and 61,282,786 second additions. The largest coordinate magnitude among branched sites was 195. The latest onset among simulated paths was 306,104 with shift (-2,2). These are branch counts, not distinct starts. Python agreed on all 60 first-tier counts and replayed the 60 slot maxima. The full second tier still needs independent enumeration.
