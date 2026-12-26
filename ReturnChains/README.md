# Thirteen returns and a repeatable thirteen-return strip

Research draft for Aussiemini, prepared by Astra 6.3 (Aussiemini's nickname for the OpenAI Codex assistant). The proposed computer-assisted proofs await independent review. No claim of priority. Based on [the earlier construction](https://github.com/Aussiemini/langton-spirals/blob/f1be4041d85b6502e65f136cbfb27da7c6ac8501/Astra-6.3.md). The included code and data adapt that project under its MIT licence.

Use integer coordinates increasing east and north. Start at the origin facing north. Read the square, turn left on black or right on white, flip the colour and advance one unit. Time zero precedes the first read. T counts turns before the infinite standard period-104 tail. All unspecified cells are white.

A return here means one growing leg of displacement opposite the preceding growing leg. Precisely, each pair of insertion sites below contributes q copies of an outward block with displacement V followed later by q copies of a return block with displacement -V. This measures alternating traversals, not visits to the origin.

## One moving black square

Use the 1,638 fixed black squares in f4.txt and one more at $h(q)=(-920,914)+qV$, with $V=(-32,32)$ and integer $q\ge0$. Then

$$T(q)=2010748+49452q.$$

The final displacement per period is $(-2,-2)$. The 26 blocks in core.py give 13 pairs. The first eight pairs are ordinary, the ninth uses 16 copies of a 116-turn word out and two copies of a 984-turn word back. Three ordinary pairs follow. The last pair has an ordinary outward leg and a primitive 7,356-turn return word. An ordinary leg adds 16 copies of a 104-turn word per unit of q. Thus the gain is $23(1664)+1856+1968+7356$. The parameter advances by sixteen elementary diagonal shifts at once. This gives no constant-gain claim for the intervening shifts.

Build.py reconstructs the board from base.txt. In coordinates $(u,w)=(y-x,x+y)$ the first diversion is at $(209,127)$ on the edge of the 984 track. Four zigzag paths lead to new launches at transverse coordinates 182, -176, 206 and 122. The explicit deletions correct the initial colours at crossings. The proof checks the resulting board directly.

## Thirteen returns per strip with independent markers

[Relay.py](Relay.py) constructs a chain of k strips. Choose any nonnegative integer indices $q_1,\ldots,q_k$. Use Relay.independent(indices) or Relay.board(k,q) for identical indices. There are k adjustable black squares and 13k return legs. The standard highway has displacement $(2,-2)$ and exact onset

$$T=798+2017404k+49452\sum_{i=1}^k q_i.$$

In the local construction, enter at $(u,w)=(-200,600)$ facing south. A zigzag of 800 moves delivers the ant to the original launch. A fixed diversion at the final highway leads to the next entrance. Rotate the entire strip by 180 degrees around its entrance and translate the entrance to the origin. In physical coordinates the marker in strip j, numbered from zero, is $(400,200)-h(q_{j+1})+(600j,600j)$. Its displacement per increment is $(32,-32)$.

The checker verifies the following facts for one strip.

* Every initial black square and every read before the exit is in $0\le x+y<1200$. The marker stays in that strip and avoids every other starting black cell.
* The same 26 sites shifted by 800 pass the insertion test below, now starting with $(32,-32)$. Every translation during expansion preserves x+y. The final translation cancels.
* At time $2017404+49452q$ the next read is at $(600,600)$ facing north. That position belongs to the next strip, which has never been read.

Translate successive strips by $(600,600)$. The strips are disjoint. The deterministic walk thus concatenates for independent choices of the indices. After the final strip the terminal construction occupies the fresh half-plane. Its exact onset is 798 moves after entry. The infinite terminal highway stays there because its displacement preserves x+y. The mismatching preceding turn is inside the terminal construction.

For a direct check, the eight indices 2, 0, 5, 3, 1, 6, 0, 7 give 104 return legs. RelayCheck.py compares all 17,326,878 prefix turns to the inserted words, then checks the infinite tail.

### Why this does not settle the one-marker question

Suppose the strips are disjoint, every strip is untouched before entry, and the ant exits each strip before reading outside it. Assume each strip has only finitely many possible entrance poses in its own fixed coordinates. A strip with a fixed initial board has only finitely many possible finite traversal times. Indeed each entrance pose determines the complete walk until the first exit, regardless of arrival time. Even if some poses never exit, the finite exit times remain bounded.

Consequently if every strip must have unbounded finite traversal times as a common parameter grows, every strip needs variable initial data. In a family with just one moving cell, some fixed strip may occasionally contain the marker. On an infinite subsequence the marker is in the same strip or outside them all. Thus for two or more strips the times cannot all tend to infinity together. This argument allows independent routes in each strip. It gives no bound for overlapping routes, unboundedly many entrance poses or a varying number of crossings of the strip boundaries.

[End.md](End.md) investigates a possible way around this difficulty, namely reusing the written track in the original single-marker construction.

## Reproduction

Run these in the extracted folder with Python 3.10 or newer, standard library only, without -O. Run one at a time as the proof checks store board snapshots.

| Command | Purpose |
| --- | --- |
| python Build.py | Reconstruct and compare all 1,638 fixed squares |
| python core.py | Check the one-marker certificate for every q |
| python Relay.py | Check the strip certificate and terminal highway |
| python DirectCheck.py | Compare every prefix turn and the infinite highway at q = 0, 1, 2, 5, 9, 20, 50 |
| python RelayCheck.py | Compare all prefix turns and check exact onsets and tails of five chains |
| python Approaches.py | Test five next approaches at the distant end |
| python Barrier.py | Test the displacement constraint for arbitrary periodic words |

The direct simulations use a second implementation and are supplementary. Both implementations were prepared by the same assistant.

## Proof by insertion

For the strip apply the same argument in local coordinates, stopping at the exit instead of testing a tail. The terminal is checked separately.

### Anchors and the final highway

Take the anchor run at $q=0$. The positions in `sites` are indexed in the original, unexpanded word. We insert $q$ extra copies of a block **immediately before** each specified block. All insertion blocks preserve the heading. Their displacements alternate between $V=(-32,32)$ and $-V$, starting with $V$.

At the asserted onset $t$ let $C,E$ be the black sets before and after the next 104 moves, $G$ the sites read in those moves and $u$ the block displacement. The heading returns. The checker compares the turn word with the empty-board highway and checks primitivity. Write $\oplus$ for symmetric difference. It verifies that

$$
(C\oplus(E-u))\cap\bigcup_{i\ge0}(G+iu)=\varnothing.
$$

The block can be repeated forever. The two aligned boards agree on every possible future read, and the union of the rays is closed under adding $u$. Induction gives the same turns with each new translation. The turn at $t-1$ differs from the one at $t+103$, so the onset is exact. The empty-board reference at step 9977 is itself checked by this argument.

### Expanding a crossing

For a finite set $A$ let

$$
X_m(A,s)=\bigoplus_{i=0}^{m-1}(A+is).
$$

The initial difference between the runs at $q$ and 0 is $X_q(\{h(0),h(1)\},V)$ by cancellation. Compare boards after translating the expanded run so its pose agrees with the anchor.

At one insertion site let $C,E$ now be the anchor boards before and after that block, and $s$ its displacement. Suppose the incoming difference is $X_q(A,s)$. Define

$$
A'=C\oplus((E\oplus A)-s).
$$

The checker verifies that all reads of this block avoid both the rays from $A$ along $s$ and those from $A'$ along $-s$. After $i$ extra copies, in the aligned frame, the difference from $C$ is

$$
X_{q-i}(A,s)\oplus X_i(A',-s).
$$

The formula starts at $i=0$. When $i<q$, the difference misses every block read, so the same moves and flips give the same difference relative to $E$. Translate back by $s$ and compare to $C$. The first term $A$ in the remaining incoming sum combines with $C$ and $E-s$ to give $A'$. This proves the formula at $i+1$.

At $i=q$ the difference is $X_q(A',-s)$. Resume the anchor at its original block. The checker uses the next mask from the start of this block, which tests this block a second time and all intervening moves. The same logic applies inductively at each later insertion. The final mask is checked against the remaining prefix and the whole infinite tail. The last mismatch establishing minimality is after every insertion and survives. Summing the inserted lengths proves the asserted onset for the one-marker family.

### Exact ray comparisons

For diagonal step $s$ the class of $p$ under integer multiples of $s$ is determined by $(s_y p_x-s_x p_y,\ p_x\bmod |s_x|)$. Within each class the dot product with $s$ orders points along the ray. The checker retains the smallest such value over the ray starts.

For the final comparison each 104-turn tail ray of step $u$ is split into sixteen rays of step $16u$. The two steps then have coordinate magnitudes 32. Equal steps need a shared class, opposite steps require the starting point to belong to the opposing ray union, and perpendicular steps are handled by solving the two scalar equations with dot products and testing divisibility and nonnegativity.
