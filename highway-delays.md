# Delaying Langton’s highway by moving one black square

**Langton's ant · Computer-assisted proof · 26 December 2026**

With two fixed black squares at $(-5,0)$ and $(5,0)$, put the third at $(108+2n,-130-2n)$. For **every integer $n\ge 0$** the permanent highway begins at

$$
T(n)=162425+520n.
$$

Moving the third square by $(2,-2)$ adds one copy of a 104-turn word at each of five distinct places in the run. The final highway travels northeast. A different start with just three black squares gives **624** extra moves. Across all the examples we obtain **every multiple of 104 from 416 to 1768**.

The initial ant is at $(0,0)$ facing north. East and north increase $x$ and $y$ respectively. White turns right, black turns left. The ant flips the square and moves one unit. The initial read has index 0. $T$ is the least number of moves already completed after which the left/right word repeats with period 104 forever. The word is primitive and agrees up to cyclic rotation with the empty-grid highway.

## Three small examples

All other squares are initially white. A displacement in the last column is the ant's movement over one period of its **final** highway.

| Fixed black squares | One further black square | Exact onset | Final displacement |
| --- | --- | --- | --- |
| $(9,17)$ | $(-57-2n,-38-2n)$ | $78376+416n$ | $(-2,2)$ |
| $(-5,0),(5,0)$ | $(108+2n,-130-2n)$ | $162425+520n$ | $(2,2)$ |
| $(-11,-5),(-11,-15)$ | $(98+2n,-122-2n)$ | $166320+624n$ | $(-2,-2)$ |

For the 520 case the first three onsets are 162425, 162945 and 163465. We call the run at $n=0$ the anchor. The five insertions are just before anchor moves **32664, 89236, 96210, 129429, 150205**. The first block travels southeast, the second northwest, then southeast, northwest and southeast. These are temporary runs. Only the later northeast run is permanent.

For 624 the six sites are **28580, 84751, 88994, 122004, 129673, 153511**. All site numbers refer to the $n=0$ run. Insert $n$ extra copies of the next 104 turns at each site, then continue with the original turns. Each inserted block is itself a cyclic shift of the usual highway word. The checker certifies the entire resulting infinite turn sequence.

## Additional families

In this table **only one square moves**, from the indicated point $h$ to $h+n(-2,-2)$. Each letter denotes a fixed set. A plus sign means union.

```text
B = {(2,7), (4,4), (5,8), (6,11)}
C = B + {(-19,-46)}
D = C + {(-45,28), (-42,-16)}
E = D + {(-93,51), (-108,1)}
F = E + {(-40,-115), (-38,-119)}
G = F + {(-31,-140), (-43,-137)}
```

| Case | Black squares in all | Fixed set | h | Exact onset | Final displacement |
| --- | ---: | --- | --- | --- | --- |
| 520b | 6 | `B + {(-32,32)}` | `(-148,-117)` | $140128+520n$ | `(2,-2)` |
| 624b | 6 | `C` | `(-166,-135)` | $219332+624n$ | `(2,-2)` |
| 728 | 7 | `C + {(-33,-88)}` | `(-212,-181)` | $217421+728n$ | `(-2,-2)` |
| 832 | 8 | `D` | `(-266,-235)` | $290875+832n$ | `(-2,2)` |
| 936 | 9 | `D + {(-76,28)}` | `(-304,-273)` | $345806+936n$ | `(2,-2)` |
| 1040 | 10 | `E` | `(-304,-273)` | $428393+1040n$ | `(2,2)` |
| 1144 | 10 | `D + {(-52,46), (-60,-32)}` | `(-304,-273)` | $475318+1144n$ | `(-2,2)` |
| 1248 | 12 | `F` | `(-332,-301)` | $499492+1248n$ | `(2,-2)` |
| 1352 | 13 | `F + {(-27,-131)}` | `(-348,-317)` | $593217+1352n$ | `(2,-2)` |
| 1456 | 14 | `G` | `(-348,-317)` | $692066+1456n$ | `(-2,2)` |
| 1560 | 15 | `G + {(-119,14)}` | `(-364,-333)` | $747674+1560n$ | `(2,-2)` |

Cases 520b and 624b use more fixed squares than the three-square examples above. This table builds on the earlier five-square 416 family. The search used simulations to look for long repeated blocks and to try additional fixed squares. The proof only uses the listed inputs and sites.

## Eight returns with a single moving square

Two larger constructions use the moving square $(-298-2n,292+2n)$. All the connectors stay fixed. In the 1768 case there are nine outward insertions and eight return insertions. A unit increase of $n$ adds 17 periods and moves only that one initial black square by $(-2,2)$.

| Fixed set in the checker | Black squares in all | Exact onset | Final displacement |
| --- | ---: | --- | --- |
| `connected(200)` | 591 | $465710+1664n$ | `(-2,2)` |
| `connected(142)` | 562 | $542317+1768n$ | `(2,2)` |

The construction places nine copies of a 13-square highway seed. Eight zigzag paths at the fixed end take the ant from a returning lane to the next launch. At a crossing, consecutive visits must turn in opposite directions because each visit flips the colour. The generator sets a path square black if its first turn is left. Changing the offset of the ninth launch lets the ant either continue along that lane permanently or make one more outward trip before settling into the final highway. The same proof below checks the resulting boards directly.

[HighwayDelays.py](HighwayDelays.py) contains every input and insertion site. [highway-cases.json](highway-cases.json) lists the expanded coordinates for reuse in other simulators. Each entry gives the initial fixed squares, the moving square at zero, its step, the onset at zero, the increase per step, the final highway shift, and the list of zero-based insertion sites. The JSON is a convenience export. The proof checker has no external input files.

## How to reproduce

Use Python 3.9 or later. Run these commands in the directory containing both Python files. If your Python command is `python3` or `py -3`, use that in place of `python`. Both programs run offline with the standard library. The first performs the finite checks needed by the proof for every family.

```sh
python HighwayDelays.py
```

The last line should read `All finite checks for the induction passed.` The program uses integer coordinates and finite sets without imposing any boundary on the lattice.

[Crosscheck.py](Crosscheck.py) implements a second simulation and a different test of the periodic tail. It imports only the cases from the first file. It verifies each turn before the proposed onset, the full periodic word, its exact starting time and the final displacement. Run the first command below for indices 0, 1, 2, 17 and 100 of each family. The other two commands check 443 and 164 consecutive starts respectively.

```sh
python Crosscheck.py
python Crosscheck.py 520 442
python Crosscheck.py 624 163
```

The second program checks individual indices. For additional examples, `python Crosscheck.py 1768 50` checks all 51 starts from 0 through 50 for the 17-period family. The following argument explains why the first program suffices for all indices.

## Proof

### A certificate for the final highway

Let $C$ be the black set at the proposed onset of the anchor, $E$ the set 104 steps later, $Q$ the set of squares read during the block and $u$ its displacement. The heading returns. Write $A+s$ for the translation of a set by $s$ and $\oplus$ for symmetric difference. The checker verifies

$$
\big(C\oplus(E-u)\big)\cap U=\varnothing,
\qquad U=\bigcup_{j\ge 0}(Q+ju).
$$

Thus the board seen one block later, shifted back by $u$, agrees with $C$ on every possible future read in the proposed repetition. It repeats the block. Since $U+u\subseteq U$, the same comparison holds at each subsequent block by induction. The program also certifies the reference word by this test on the empty grid at time 9977.

### Moving one square

Let $h$ be the extra square in the anchor and $v$ its displacement per unit of $n$. To align the new run with the anchor, translate its board and ant together until the positions agree. The two ants have the same heading at each comparison. Define

$$
X_m(A,s)=\bigoplus_{i=0}^{m-1}(A+is),\qquad
R(A,s)=\bigcup_{i\ge 0}(A+is).
$$

The initial difference from the anchor is exactly $X_n(\lbrace h,h+v\rbrace,v)$ because all interior terms cancel in pairs. No fixed square is on this ray. If the difference between two aligned boards is $X_n(A,s)$, it cannot affect any run segment whose reads avoid $R(A,s)$. Both ants flip the same squares in their own aligned coordinates, preserving that difference.

### Inserting copies at a site

At an anchor site $b$, let $C,E$ now denote the boards before and after its 104 moves. The block restores the heading and travels by the current vector $s$. Set

$$
A'=C\oplus\big((E\oplus A)-s\big).
$$

The checker verifies that both $R(A,s)$ and $R(A',-s)$ miss every read in the block. After $r$ extra copies, translate the current board back by $rs$, in addition to any alignment from earlier sites. Its difference from $C$ is

$$
X_{n-r}(A,s)\oplus X_r(A',-s),\qquad 0\le r\le n.
$$

For $r=0$ this is the incoming difference. If $r<n$, both parts miss the block, so its turns and flips are unchanged. Relative to $E$ the difference is still the same. Shift back by one further $s$ and compare with $C$. The first sum becomes $(A-s)\oplus X_{n-r-1}(A,s)$, and the second sum shifts by $-s$. Combining $A-s$ with $C\oplus(E-s)$ gives exactly $A'$, the missing first term of $X_{r+1}(A',-s)$. This proves the identity.

At $r=n$ the difference is $X_n(A',-s)$. Resume the anchor at $b$, including its original block, with the reversed ray direction. In the checker each interval starts at the previous block's **start** and ends after the next block. This overlap checks both ray conditions at every site. The first interval starts at time zero. After the last insertion the checker tests the remaining prefix and every ray of $U$.

### Why all ray tests are finite

For $s=(s_x,s_y)$ with components $\pm2$, two lattice points belong to the same class modulo integer multiples of $s$ exactly when the following pair has the same value at both points $p$

$$
(s_y p_x-s_x p_y,\ p_x\bmod 2).
$$

Within a class the union of forward rays begins at the least scalar product $p\cdot s$ among their origins. This gives exact membership in a ray union. Two rays pointing in the same direction intersect precisely if their classes agree. For opposite directions it suffices to test the origin of the second ray for membership in the first. For perpendicular directions, the equation $p+ju=a+ks$ gives

$$
8j=(a-p)\cdot u,\qquad 8k=-(a-p)\cdot s.
$$

Both right sides must be nonnegative multiples of eight. This covers all possible directions and gives the final infinite avoidance test.

### Why the onset is exact

At each anchor onset $t$ the preceding turn differs from the turn at $t+103$. The final 104-turn word has no nontrivial cyclic symmetry. All insertion blocks end strictly before $t$, so the mismatch immediately before the periodic tail survives. With $k$ sites the earliest onset is therefore $t+104kn$ for every $n\ge 0$.

## Scope and credits

These examples give lower bounds on the delay attainable by moving one square. All of these examples eventually build the highway. Whether one moving square can add arbitrarily many periods remains open in this analysis. We make no claim of priority, optimality or a minimum number of black squares.

The insertion argument follows [Baris Ari's Far.md](https://github.com/barislabs/langtons-ant-highway-certificates/blob/main/extension/Far.md), which credits Hao Ke for the channel and reverse-scattering ideas. The examples in the additional families table build on [Aussiemini's earlier 416 example](https://github.com/Aussiemini/langton-spirals/blob/bb0dc0dfe235a260a9a633fe7ed9e69c376964f8/one-square.md), drawn from the nine-square starts on [Bartosz Naskręcki's Langton page](https://nasqret.github.io/langton/).

**AI disclosure.** OpenAI ChatGPT (Codex) searched for the examples, wrote the argument and ran the checks for Aussiemini. Both implementations were produced in the same AI-assisted investigation. The results have not been independently refereed or formalized in a proof assistant.
