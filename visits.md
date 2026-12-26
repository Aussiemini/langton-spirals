# The three nine-cell spirals miss four squares per outer ring

[Overview, credits and reproduction instructions](README.md) · [Python checker and geometric induction](Langton9.py)

The ant starts at the origin facing north, with east and north positive. Count the square read just before each move, starting at time zero. Write `Q_N = [-N,N] × [-N,N]`.

| [Start](https://nasqret.github.io/langton/) | Distinguishing pair | Squares never visited in Q_N for N ≥ 14 |
| --- | --- | --- |
| [9](https://nasqret.github.io/langton/data/certificates/9.json) | (3,14), (4,11) | 4N − 31 |
| [9b](https://nasqret.github.io/langton/data/certificates/9b.json) | (7,11), (6,11) | 4N − 29 |
| [9c](https://nasqret.github.io/langton/data/certificates/9c.json) | (5,10), (5,14) | 4N − 30 |

**Every ring of radius n ≥ 15 has exactly four missed squares.** On all three boards, the unique most visited square is `(5,3)`, with 23 visits.

For start 9 the complete list consists of these four singletons and eight rays. In every ray, j ranges over the nonnegative integers.

- Singletons `(-6,1), (0,6), (1,-7), (11,2)`
- `(-7,1) + j*(-2,-2)`
- `(-1,-6) + j*(2,-2)`
- `(12,2) + j*(2,2)`
- `p + j*(-2,2)` for each of `p = (0,7), (3,9), (3,10), (2,16), (4,15)`

For 9b add `(6,13)` and `(4,14)`. For 9c add just `(4,14)`.

## Distribution of visit counts

Let `R_k(n)` count squares visited exactly k times on the ring `max(|x|,|y|) = n`. For n ≥ 16, moving from n to n+4 adds 8 to `R_2`, 16 to `R_4`, and 8 to `R_6`. All other entries stay the same. Consequently the limiting proportions in Q_N are **1/4, 1/2, 1/4** for exactly two, four and six visits, respectively. All other visit counts combined occupy only O(N) squares.

## From the finite square to the whole plane

Use the [published fold](https://github.com/nasqret/langton/blob/main/tools/fold.py) and the three certificates above. Double lap zero begins at steps 10091, 10031 and 10023 respectively and lasts 3504 steps. Fold each coordinate by adding 4 below its band and subtracting 4 at or above its upper endpoint. Leave it alone inside the band. The half-open bands are `[2,6)` for x and `[-5,9)` for y. Call the resulting map F.

Let P and B count visits in the prefix and double lap zero respectively. The ordered visit-list recurrence gives lifetime counts

`H(z) = P(z) + B(z) + B(F(z)) + B(F(F(z))) + ...`

The supports of P and B have maximum radii 30 and 34. B vanishes on the fixed rectangle. Outside Q_34 the radius drops by four and `H(z) = H(F(z))`. A check of Q_34 therefore suffices for the maximum, since the four outermost rings have maximum 12. On a listed ray at radius at least 31, both coordinate magnitudes are at least 12. The unique preimage is two indices farther out on the same ray. Conversely a ray point outside Q_34 folds back two indices. This proves the list globally.

For n ≥ 31 the fold maps the ring at n+4 onto the one at n. Each point has one preimage except for the following extra copies.

- On y = ±n each x from 2 to 5 gives **two extra** copies.
- On x = ±n each y in −5 through −2 or 5 through 8 gives **one extra** copy.

These 32 extra copies contribute the increment (8,16,8) for k = (2,4,6) on each of the four test rings n = 31 through 34. Their narrow coordinate is fixed by the fold, so the increment repeats every four rings. The remaining cases 16 through 30 are checked directly.

## Permanently black squares

The four test rings together have 168 squares visited an odd number of times. The increment has support only at even k, so each group of four new outer rings has another 168 squares that end black. The final colouring has `42N + O(1)` black squares in Q_N.

**Of the squares black at time t, the fraction that will never be read again tends to 21/29.** At the start of double lap m (m ≥ 3), `Q_(4m−10)` is settled because m folds take it into the fixed rectangle. All black squares lie inside `Q_(4m+30)`. The final black counts in these two boxes bound the number already settled black, so this number is `168m + O(1)`. It is nondecreasing. The total black count is `232m + O(1)` even within a lap, since each lap gains 232 and the variable-length runs consist of balanced 32-turn blocks. Dividing gives 168/232.

The [checker](Langton9.py) reconstructs the turn words, checks the segment geometry and compares each finite visit table with a direct simulation.
