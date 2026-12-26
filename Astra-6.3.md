# Arbitrarily large one-step delays in Langton's ant

**Aussiemini · 26 December 2026 · Computer-assisted research note for review**

Move one initially black square by $(-2,2)$. Can that one move delay the start of the permanent highway by exactly $k$ standard periods? **For every integer $k\ge 0$ the construction below gives such a pair of starts.** Both final highways even have the same displacement $(2,2)$ per 104 steps. Their phases and locations may differ.

One fixed background suffices to obtain unbounded positive differences. Eight fixed backgrounds suffice to obtain every nonnegative integer multiple of 104. Each has 511 fixed black cells. The moving cell is the 512th.

A stronger question remains open here. Can one obtain arbitrarily large $k$ with a background on which **every** successive move adds the same $104k$ steps? Our jumps occur at selected adjacent positions. We also give an example with a constant increment of 2,000 steps, which is not a multiple of 104.

## Construction

The ant starts at $(0,0)$ facing north. East and north increase $x$ and $y$. Read, turn right on white or left on black, flip, then move one unit. The first read has time 0. The onset $T$ is the earliest time from which the infinite turn sequence is a cyclic phase of the ordinary primitive 104-turn highway.

Take the 509 fixed black cells $F$ in base.txt, one integer pair per line. Everything else starts white except as specified below. For an integer $j$ between 0 and 7 add two fixed black squares

$$
P_j=\{(1485-2j,1420-2j),\ (1487-2j,1426-2j)\}.
$$

For each integer $n\ge0$ the moving black cell is

$$
h(n)=(-408-2n,\ 402+2n).
$$

Let $T_j(n)$ be the onset for $F\cup P_j\cup\{h(n)\}$. The following identities hold for all integers $q\ge0$.

$$
\begin{aligned}
T_j(8q+1)&=698257-104j+15224q,\\
T_j(8q+2)&=698257+16056q,\\
T_j(8q+2)-T_j(8q+1)&=104(8q+j).
\end{aligned}
$$

For a requested gain of $k$ periods, write $k=8q+j$ with $0\le j<8$. Use that same $P_j$ in both runs. Compare $n=8q+1$ and $n+1$. Only $h$ moves. In particular, holding $j=0$ fixed realizes every multiple of eight periods. All starts in these families reach the standard highway.

### Example with 1,000 periods

Here $j=0$ and $q=125$. Include $(1485,1420)$ and $(1487,1426)$ in both runs.

| Index | Moving black cell | Exact onset | Highway displacement |
| ---: | --- | ---: | --- |
| 1001 | `(-2410,2404)` | 2,601,257 | `(2,2)` |
| 1002 | `(-2412,2406)` | 2,705,257 | `(2,2)` |

The difference is 104,000 steps. These two runs are included in the separate Java check.

## The eight residue classes

First omit the pair $P_j$. Write $T_*(n)$ for the onset using $F\cup\{h(n)\}$. In row $r$ of the following table, $T_*(8q+r)=A_r+B_rq$. For **every** choice of the auxiliary pair, only row 1 changes. Its new intercept is $698257-104j$. Its slope and highway displacement are unchanged.

| $r$ | $A_r$ | $B_r$ | Highway displacement |
| ---: | ---: | ---: | --- |
| 0 | 611039 | 15224 | `(2,2)` |
| 1 | 616681 | 15224 | `(2,2)` |
| 2 | 698257 | 16056 | `(2,2)` |
| 3 | 662329 | 15224 | `(2,-2)` |
| 4 | 616656 | 15224 | `(2,-2)` |
| 5 | 738429 | 15224 | `(-2,-2)` |
| 6 | 817323 | 16536 | `(2,2)` |
| 7 | 635655 | 15224 | `(2,-2)` |

In particular the underlying example with 510 cells already has unbounded jumps of both signs. The changes from rows 1 to 2 and 2 to 3 are $81576+832q$ and $-35928-832q$. Even $T_*(n)/n$ fails to converge. Its three subsequential limits are 1903, 2007 and 2067. The least eventual modulus for affine laws on the residues is 8. Indeed any modulus not divisible by 8 mixes row 6 with a row of different limiting slope on some arithmetic progression.

## Why the slopes differ

The first 16 long crossings use the ordinary 104-turn word. Then a 116-turn motion follows a previously written strip. A 984-turn return travels eight times as far per block. As the moving cell advances, the phase of that return at the fixed end depends on the residue modulo eight. The resulting journeys can differ in length by an entire further crossing.

For one increase of $q$ the first 16 sites each gain eight ordinary periods. The next two sites gain eight 116-turn blocks and one 984-turn block. These contribute

$$
16\cdot832+928+984=15224.
$$

Row 2 gains a further 832 steps, while row 6 gains a further 1312 steps. The lengths 116, 984 and 1312 refer to repeated finite portions of these trajectories. Every final highway in the table has period 104.


## Verification

[Download the complete research package](Astra-6.3.zip) and extract it. The README contains the insertion proof and reproduction instructions. Run python Jumps.py to verify all 16 certificates. The separate Java checker tested 192 starts. The archive also contains the offline calculator in German, the width argument and the constant 2,000-step example.

**AI disclosure.** **Astra 6.3** (Aussiemini's name for the OpenAI Codex assistant) derived these proposed results, prepared the programs and ran the checks at Aussiemini's request. Both implementations are part of the same investigation. The results have not been independently refereed or formalized in a proof assistant. No claim of priority is made.
