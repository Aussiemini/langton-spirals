# Nine black squares, 3,031,125 moves before the highway

A reproducible lower bound for Langton's ant, 26 December 2026. For the Busy Ant table this gives **J(9, 200) >= 3,031,125**. The actual maximum coordinate radius is 178. No exhaustive search or claim of optimality or priority. External review is pending.

    9: -149,-130 -151,-141 -178,-119 -58,-177 98,-38 -49,110 -101,23 72,-23 91,6

Start at (0,0) heading north, with east and north positive. All unlisted squares are white. Read the current square, turn right on white or left on black, toggle the square and move. T counts completed moves before the infinite periodic turn sequence starts. Its least period is 104, and each period shifts the ant by (-2,-2).

## Four lower bounds at radius 200

Each row is a separate start. The actual radius is the largest absolute coordinate of any black square. The last column is the displacement per 104 moves.

| Black squares | Line in [starts.txt](starts.txt) | Actual radius | Highway onset T | Shift |
| ---: | ---: | ---: | ---: | --- |
| 6 | 6 | 182 | 1,667,001 | (2, -2) |
| 7 | 7 | 182 | 2,086,897 | (2, 2) |
| 8 | 8 | 188 | 2,601,745 | (2, -2) |
| 9 | 1 | 178 | 3,031,125 | (-2, -2) |

The [verification output](checked.log) follows the same line order as the input file. The seven- and eight-square prefixes of the nine-square start appear separately on lines 3 and 2.

## What changed

The original ten-square start at T = 3,273,413 is line 5 of starts.txt. Each of its ten one-square deletions, in coordinate order, is in deletions.txt. The largest T among them is 2,752,098, from deleting (-155,67). The new nine shares three squares with that start.

The successful reduction uses the other ten-square start at T = 3,029,038 (line 4). Keep its first seven coordinates. Replace (-3,118), (-27,132) and (-198,-25) with (72,-23) and (91,6). The resulting walk takes 2,087 more steps before the highway and uses one fewer black square.

| Start | T | First read of added square | Gain in T |
| --- | ---: | ---: | ---: |
| Common seven | 1,766,310 | | |
| Add (72,-23) | 2,374,223 | 1,754,551 | 607,913 |
| Add (91,6) | 3,031,125 | 2,259,889 | 656,902 |

The last change acts 114,334 steps before the eight-square highway would have started. The first reads count from zero.

## Check the result

Use Python 3.10 or newer, standard library only. Run inside the extracted folder.

    python ConfirmNine.py

This standalone replay takes 4,000,000 steps, then reads another 104 moves. It checks the heading, displacement, primitive period and start of the periodic tail. See single.log for the output.

To verify every comparison with a second Python implementation in PowerShell, run

    Get-Content starts.txt | python Verify.py
    Get-Content deletions.txt | python Verify.py

On macOS or Linux use python3 Verify.py < starts.txt and repeat with deletions.txt. The matching outputs are checked.log and deletions.log. Lines 6 through 9 of starts.txt give additional examples found during the search, with T = 1,667,001 (six), 2,086,897 (seven), 2,601,745 (eight) and 2,993,713 (nine).

## Why the highway persists

Let B and C be the boards before and after the 104 moves. Write v = (-2,-2) and U for all the read positions of that block together with all their forward translates by nonnegative multiples of v. The check establishes B(p) = C(p+v) on U, interpreting a board as a colour function. The ant finishes with the same heading, displaced by v. The next block therefore reads the same colours in order, since it performs the same flips on translated squares. This equality propagates because U+v is contained in U. Induction gives the infinite tail.

ConfirmNine.py checks along each ray until the horizontal projection has passed every black square of both boards. Further comparisons are white on both sides. Verify.py instead tests the aligned symmetric difference against the rays. The 104-turn word has no shorter cyclic period. Comparing turns 104 steps apart backwards locates the last mismatch at index 3,031,124, proving minimality of T for this walk.

## Repeat the two additions

For a short replay of the successful search, use JDK 21 from the extracted folder. The commands create class files and result8.txt and result9.txt. Use a fresh folder to avoid overwriting earlier output.

    javac High.java Sprint.java
    java -Xmx640m Sprint 1 stage7.txt result 0,3400,100000,2,1 0,17500,414000,2,1

The input is the common seven with its T. The program ranks fresh squares by the time of their first read, latest first. Each group of five parameters specifies how many candidates to skip, how many to try at most, the lookback from T, the number retained per worker and the sampling stride. The search also considers new squares reached just after T. It keeps one start after each round. Compare result8.txt with eight.txt and the final output with the first line of starts.txt. High.java checks the selected onsets again from step zero. This replay isolates the successful branch of a wider heuristic search. Its cutoffs have no role in the proof for the listed start.

## Credits

The first three coordinates come from [Qunxing's triple](https://github.com/Mutsu-Saki-841/Langton-Highway/blob/0912c96467d1c3bc94b8e6fadd888d92b23f0edd/volume-ii/triples/peaks/entry.txt). See the [Busy Ant question](https://github.com/nasqret/langton/issues/1#issuecomment-8100770838) and [previous search and verification code](https://github.com/Aussiemini/langton-spirals/tree/183aef3fcb382adbf678a51b478069df507b952c/BusyAnt). Prepared for Aussiemini by Astra 6.3 (Aussiemini's nickname for the OpenAI Codex assistant). The search, checks and writing were AI-assisted.
