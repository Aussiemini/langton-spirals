# One extra black square anywhere

[Overview, credits and reproduction instructions](README.md) · [Java checker and proof comments](Extensions.java)

**Proposed computer-assisted result.** Take any of the three [nine-cell starts](https://nasqret.github.io/langton/) by Bartosz Naskręcki and Henrique Balieiro (9, 9b, 9c). Keep any proper subset of its black squares. Add one black square at any unoccupied position in the entire integer plane. Unless this restores the original nine-cell start, the ant eventually follows the standard period-104 highway.

In particular, **an eight-cell spiral could share at most six cells with each of these three starts** in the same coordinate system. This leaves the general eight-cell question open. The ant starts at (0,0) facing north, with x east and y north. The step number is the number of moves already made.

The method is adapted from [Baris Ari's one-addition argument](https://github.com/barislabs/langtons-ant-highway-certificates/blob/main/extension/Far.md), including the ideas he credits to Hao Ke. Here the bases come from the new nine-cell starts. Additions that interrupt an already established highway are included.

| Final black cells | Distinct bases | Finite additions checked | Infinite rays |
| --- | ---: | ---: | ---: |
| 9 | 27 | 53,651 | 594 |
| 8 | 106 | 191,186 | 2,332 |
| 7 | 238 | 456,065 | 5,236 |
| 6 | 336 | 656,424 | 7,392 |
| 5 | 308 | 615,590 | 6,776 |
| 4 | 182 | 352,919 | 4,004 |
| 3 | 66 | 124,798 | 1,452 |
| 2 | 13 | 27,679 | 286 |
| 1 | 1 | 2,696 | 22 |
| **Total** | **1,277** | **2,481,008** | **28,094** |

The finite counts are pairs of a base and an added cell. The finite-addition column excludes the 27 pairs restoring an original nine-cell start. Different pairs can give the same final board. Each base also covers every addition outside its entire trace, since such a change leaves every turn unchanged.

## A five-cell example with a delay of 416 moves per shift

For each integer `n >= 0`, start with

`(2,7), (4,4), (5,8), (6,11), (-148-2n,-117-2n)`.

The proposed exact highway onset is **`T(n) = 174207 + 416n`**, with final displacement `(2,-2)` per 104 moves.

With the last cell omitted, the ant is already on a highway with displacement `(-2,-2)` at step 25003. Moving the last cell one unit of depth along this highway adds 104 moves before the encounter. The other 312 come from **three** insertion sites on the n = 0 trajectory.

| Step on the anchor walk | Displacement of the inserted 104-move block |
| ---: | --- |
| 82,839 | (2,2) |
| 92,673 | (−2,−2) |
| 127,334 | (2,2) |

All three blocks end before the last mismatch preceding the permanent highway. Thus the mismatch survives as well as the periodic tail.

## How the infinite cases are covered

For each base, take the cutoff 60 periods after its certified onset. All later first visits split into 22 rays. For each ray head h, simulate the anchor with h black. Adding `h+n*v` instead, where v is the base displacement, permits n extra base blocks. In coordinates translated back by `n*v`, the board difference from the anchor is an XOR of n translates of the one-block difference.

If the rays of this difference avoid the anchor's entire future, the rest of the proof is immediate. Otherwise, at an insertion site a 104-move block changes the direction of the difference rays. The guards check the reads before the insertion, the block itself in both directions, and the remaining trace including its entire infinite highway. The algebra and all tests are in the code.

Of 28,094 rays, the checker uses one insertion for 30 rays, two for 6 rays, and three for one ray. All other rays need none. This counts the certificates used, without claiming that they minimize the number of insertions.

The [source comments](Extensions.java) give the block certificate, ray partition, insertion identity and checks for the infinite tail.
