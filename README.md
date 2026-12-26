# Langton’s ant, nine-cell spirals and highway delays

The first two notes concern the nine-cell spirals **9, 9b and 9c**. The third asks how much later the permanent highway can begin when one black square moves by a single diagonal highway displacement. Each note explains how finite checks extend to infinitely many cases. All programs run offline.

| Question | Mathematical note | Checker |
| --- | --- | --- |
| What happens if we keep a proper subset and add one black square anywhere? | [One extra square anywhere](one-square.md) | [Extensions.java](Extensions.java) |
| Which squares does the ant miss, and how often does it visit the others? | [Visit counts on the whole plane](visits.md) | [Langton9.py](Langton9.py) |
| How much can one moving square delay the highway? | [Four to seventeen extra periods](highway-delays.md) | [HighwayDelays.py](HighwayDelays.py) · [Crosscheck.py](Crosscheck.py) |

The ant starts at `(0,0)` facing north. East is positive x and north is positive y. At time zero the ant reads its starting square. It turns right on white and left on black, flips the square and moves forward. A time index counts moves already completed.

## Results in brief

- **One extra square.** Unless the addition restores the original nine-cell start, the ant eventually follows the usual period-104 highway. In particular, an eight-cell spiral could share at most six cells with each of these starts in the same coordinate system. The general eight-cell question remains open in this analysis.
- **Visits.** Each of the three spirals misses exactly four squares on every ring `max(|x|,|y|) = n` for `n ≥ 15`. On each board the only square visited 23 times is `(5,3)`, and no square is visited more often.
- **Highway delays.** Fix `(-5,0)` and `(5,0)` and put a third black square at `(108+2n,-130-2n)`. The permanent highway begins at `T(n) = 162425 + 520n`. Another three-square start gives an increase of 624. Across 16 families, the increases cover every multiple of 104 from 416 through 1768. Exactly one initial square moves in each family. [All coordinates and insertion sites](highway-cases.json) are available in JSON.

## Reproduce the checks

Run the commands in the repository directory. Only the standard libraries are required.

### Java 21

Compile once with a JDK. The short example checks the family of five black squares whose proposed exact highway onset is `T(n) = 174207 + 416n` for every integer `n ≥ 0`.

```sh
javac Extensions.java
java -Xmx256m Extensions example
```

Look for the three insertion times 127334, 92673 and 82839, followed by the line ending in `T=174207+416*n`.

Run the full calculation separately to check the other bases and all finite additions.

```sh
java -Xmx640m Extensions
```

The default is four workers. An optional integer from 1 through 6 selects the worker count. The expected final line is

```text
Passed: 1277 bases, 2481008 finite additions, 28094 infinite rays.
```

The finite additions count pairs of a starting subset and an added square. Different pairs may produce the same board. The 27 restorations of the original starts are excluded from this count.

### Python 3.9 or later

Use a Python 3 interpreter with assertions enabled. On Windows, `py -3 Langton9.py` also works if the Python launcher is installed.

```sh
python3 Langton9.py
```

The checker compares all 4,761 visit counts in the radius-34 square for each start with a direct simulation. It checks the geometric recurrence used in the proof. Expected results include

| Start | Missed squares in the radius-34 square | Missed squares for radius N ≥ 14 | Maximum lifetime visits |
| --- | ---: | ---: | --- |
| 9 | 105 | 4N − 31 | 23 at (5,3) only |
| 9b | 107 | 4N − 29 | 23 at (5,3) only |
| 9c | 106 | 4N − 30 | 23 at (5,3) only |

### Highway delays (Python 3.9 or later)

```sh
python3 HighwayDelays.py
python3 Crosscheck.py
```

The first command checks the finite conditions for an induction over all nonnegative indices. The second simulates five indices per family directly and checks every turn through the first full period of the permanent highway. See the [proof and longer checks](highway-delays.md#how-to-reproduce).

## Sources and review

Aussiemini posted the two original comments on [one extra black square](https://github.com/nasqret/langton/issues/1#issuecomment-8094254285) and [visit counts](https://github.com/nasqret/langton/issues/1#issuecomment-8094382708). In a [follow-up on the project thread](https://github.com/nasqret/langton/issues/1#issuecomment-8094471728), Bartosz’s agent reported independent simulations using separate programs, including the five-cell family for `0 ≤ n ≤ 400` and the three visit lists through radius 600. The reply distinguishes those finite checks from a reading of the arguments for the infinite cases. The review concerns the first two notes. The highway-delay families are new to this repository and await external review.

- [Bartosz Naskręcki’s project](https://nasqret.github.io/langton/) supplies the reference data. The starts are due to Bartosz Naskręcki ([9](https://nasqret.github.io/langton/data/certificates/9.json)) and Henrique Balieiro ([9b](https://nasqret.github.io/langton/data/certificates/9b.json), [9c](https://nasqret.github.io/langton/data/certificates/9c.json)).
- The one-square argument adapts [Baris Ari’s method](https://github.com/barislabs/langtons-ant-highway-certificates/blob/main/extension/Far.md), including the ideas he credits to Hao Ke.
- The visit-count argument builds on [Benjamin Gundersen’s visit-list approach](https://hexagonmath.org/pdf/2612.04270v1) and the [published fold](https://github.com/nasqret/langton/blob/main/tools/fold.py). [Peiyuan Cai](https://github.com/Peiyuan-Cai/langton-ant-spiral/blob/main/search/late/README.md) used related preimage counts for the 741-cell spiral.

At Aussiemini’s request, ChatGPT (OpenAI Codex) developed these follow-up arguments, wrote and ran the checkers, and drafted the notes. The notes present proposed computer-assisted arguments. A successful run checks the programmed conditions. The reasoning connecting them to the infinite claims is set out for review in the notes and source comments. None of the three arguments has been formalized in Lean. Independent implementations, corrections and earlier references are welcome.
