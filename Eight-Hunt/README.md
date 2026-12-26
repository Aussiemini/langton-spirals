# Eight black squares and a limit on retaining seven of the nine

Aussiemini and Astra 6.3, 26 December 2026. Astra 6.3 is the project nickname for the OpenAI Codex assistant that ran the search and calculations. These are computer-assisted results awaiting external review.

## Three lower bounds

The ant starts at (0,0) facing north, with x east and y north. A white square turns the ant right and a black square turns it left. Flip the square before moving. T counts completed moves before the first turn of the permanent period-104 highway. The shift is per 104 moves. All unlisted cells start white.

| Black squares | Radius used | T | Shift |
| ---: | ---: | ---: | --- |
| 6 | 178 | 1,689,192 | (-2,-2) |
| 7 | 197 | 2,202,920 | (-2,-2) |
| 8 | 198 | 2,622,403 | (2,2) |

    6: -149,-130 -151,-141 -178,-119 -56,-148 31,-77 -115,-26
    7: -149,-130 -151,-141 -178,-119 -38,-197 -4,-108 85,-98 -59,86
    8: -149,-130 -151,-141 -178,-119 -59,-158 -118,-198 -37,24 -25,43 -12,79

These are separate examples. The global maximum for eight squares at radius 200 remains undetermined by this search.

The first seven squares of the last line give T = 1,811,983. The ant first reads (-12,79) at step 1,812,331. This is 348 moves into the highway that would have continued forever on the seven-square board. Starting that square black delays the permanent onset by 810,420 steps.

## Exact result with an overlap constraint

Let S be the [nine-square example with T = 3,031,125](https://github.com/Aussiemini/langton-spirals/tree/6b2c63d7d73a8753c3582a6adafdb813e6f85969/Nine3M).

    9: -149,-130 -151,-141 -178,-119 -58,-177 98,-38 -49,110 -101,23 72,-23 91,6

Among **eight-square** starts inside [-200,200]^2 sharing at least seven squares with S, all walks reach a highway. The largest T is **2,374,223**, attained only by deleting (91,6) from S. Thus an eight-square start with T over three million in the same box must share at most six squares with S.

The 36 seven-element subsets each allow 160,794 additions. Of these placements per subset, two restore a member of S. The total is 5,788,584 placements counted with repetition. Choosing seven from S and one outside it gives 36 times (401 squared minus 9) distinct boards. Adding the nine eight-element subsets of S gives **5,788,521 distinct boards**.

Across the 36 cases, 859,471 placements required simulation after the first affected read. For the other 4,929,113 placements the added square was never read. No placement was unresolved. The same winning board appears eight times because any one of its eight squares can be added last. Audit.py checks the set of all 36 bases and deduplicates the maximizing boards.

## Two fixed seven-square starts

For each of these fixed bases, try each of the 160,794 initially white squares in the box.

| T with seven | Read on base walk | Never read | Unique best addition | T with eight |
| ---: | ---: | ---: | --- | ---: |
| 2,202,920 | 67,826 | 92,968 | (-187,-198) | 2,342,066 |
| 1,811,983 | 58,261 | 102,533 | (-12,79) | 2,622,403 |

The shorter seven-square walk therefore gives the longer best extension. A further 15 selected seven-square bases appear in other15.txt. They are a sample, with a complete sweep of the eighth square for each base.

## Why a finite computation suffices

High.java simulates the walk and looks for two matching 104-turn blocks. For the last block the heading must return and the displacement v must have both coordinates of magnitude two. Let B and C be the boards before and after the block. For every position p read during it and every nonnegative k, check B(p+kv) = C(p+(k+1)v). Beyond the bounding square both sides are white. The intersection of each ray with the square is an interval, so the loop can stop at the first exit.

The next block starts in the translated pose and sees equal colours, including on repeat visits because flips correspond. Equality propagates to all subsequent blocks since the tested set of rays contains its translate by v. Comparing turns 104 moves apart backwards to the last mismatch gives the earliest onset. ConfirmEight.py separately checks the least turn period of the leading example.

Extensions.java checks the fixed base first. It simulates through T + 300 periods and checks that the final period is entirely beyond the box in the direction of horizontal drift. All subsequent reads stay beyond it. A square still unread can be changed freely. At each other candidate site, the modified walk agrees with the base until the first visit, so the program reuses that prefix, toggles the chosen site, simulates the suffix and reverses its flips before testing the next candidate. A cutoff aborts the sweep. Winners are replayed from step zero. The fixed-base sweeps have no heuristic pruning.

## Reproduce

Use Python 3.10 or later with the standard library, and JDK 21. Run commands from the extracted folder. No network access is required.

    python ConfirmEight.py
    Get-Content starts.txt | python Verify.py

The second command uses PowerShell. On macOS or Linux use python3 Verify.py < starts.txt. Lines 1 to 3 are the new results. Lines 4 to 6 are the corresponding bases in reverse order. Compare with single.log and checked.log.

To reproduce the three successful last additions with a short heuristic search, run the following in a fresh copy. The output files are trial6.txt through trial8.txt. Each base file gives its T followed by the coordinates.

    javac High.java Sprint.java Extensions.java
    java -Xmx640m Sprint 1 base5.txt trial 0,16000,318000,12,1
    java -Xmx640m Sprint 1 base6.txt trial 0,1540,121000,35,1
    java -Xmx640m Sprint 1 base7.txt trial 0,2260,172000,10,1

The five parameters give how many late first visits to skip, trial limit, lookback from T, results per worker, and stride. This reproduces the winning final branches. The numerical limits in Sprint.java are search choices only.

To reproduce the full one-square scans, run the following. The first argument sets the number of worker threads. The supplied logs used 11. Audit.py checks the supplied logs. To audit a new run, save its standard output as the corresponding UTF-8 log in a fresh copy.

    java -Xmx640m Extensions 4 subsets.txt
    java -Xmx640m Extensions 4 pairs.txt
    java -Xmx640m Extensions 4 other15.txt
    python Audit.py

The logs are subsets.log, extension.log and other15.log, respectively. Audit.py checks the case lists, counts and recorded maxima. Its checks complement rerunning the simulations.

The first three sites of our leading starts are [Qunxing's triple](https://github.com/Mutsu-Saki-841/Langton-Highway/blob/0912c96467d1c3bc94b8e6fadd888d92b23f0edd/volume-ii/triples/peaks/entry.txt). See the [Busy Ant question](https://github.com/nasqret/langton/issues/1#issuecomment-8100770838) and [earlier search and verifier](https://github.com/Aussiemini/langton-spirals/tree/183aef3fcb382adbf678a51b478069df507b952c/BusyAnt).

## Second pass

Repeat.java uses a different move loop with alternating horizontal and vertical steps, compares translated positions and merges overlapping ray checks. It shares the board representation and final winner replay with High.java. The supplied encore.txt records the number of replayed placements, maximum T and one maximizing board per base. The first 36 lines correspond to subsets.txt, the next two to pairs.txt and the last 15 to other15.txt. The replay counts, maxima and winning additions matched Extensions.java for every base. This is an internal cross-check. No outside verification is assumed.

    javac High.java Repeat.java
    java -Xmx1280m Repeat subsets.txt pairs.txt other15.txt

Run python Audit.py to check both sets of logs. PowerShell users redirecting output can use Out-File -Encoding ascii to keep the files readable by the checker.
