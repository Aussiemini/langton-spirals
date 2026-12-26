# Busy Ant | 22 starts for 24 open entries

Computational search for Aussiemini, 26 December 2026. Astra 6.3 (Aussiemini's nickname for the OpenAI Codex assistant) prepared the search and checks. No claim of priority or optimality. These are candidate lower bounds, pending external verification. The comparison uses [the public table](https://nasqret.github.io/langton/#busy) and [its data](https://nasqret.github.io/langton/data/busy.json) as read on 26 December 2026. The live table may change.

## Quick check

Use Python 3.10 or later, standard library only. From the extracted folder in PowerShell, run

    Get-Content starts.txt | python Verify.py

On macOS or Linux run

    python3 Verify.py < starts.txt

The 22 outputs are in direct.log. Each line reports the actual number of black squares, their maximum coordinate radius, exact highway onset T and displacement per 104 turns. The file results.csv includes all 24 comparisons. The eight-cell start of radius 6 improves three entries. The ant begins at the origin facing north. East and north are positive. White turns right and black turns left. The cell is flipped before moving. T counts completed moves before the periodic tail begins.

## Longest example

With the first eight cells of the top line the highway starts at 2,223,191. Add (63,-45), a square first read at time 2,218,286. This changes the path 4,905 moves before that highway would have started. The new onset is 2,675,731 with shift (2,-2), a delay of 452,540 relative to the eight-cell start. Run python First.py to see all nine first reads.

## Sources and search

The first four lines of seeds.txt are triples by [Qunxing](https://github.com/Mutsu-Saki-841/Langton-Highway/blob/0912c96467d1c3bc94b8e6fadd888d92b23f0edd/volume-ii/triples/peaks/entry.txt). Line five is from [Oliver Boersma](https://github.com/oliverboersma/langtons-ant-4x4/tree/main/near). Lines six and seven are by [Kenichi Osaki](https://github.com/To-marigi/langtons-ant-highway), with line seven from [the radius-five census](https://github.com/To-marigi/langtons-ant-highway/tree/main/box11_k7). These are reference inputs as listed by nasqret. The first number in each line is the reference onset.

For radii 50, 100 and 200 we started with Qunxing's triples. We ranked candidate additions by the time of the first read, tried late additions from that point, kept several long runs at each stage and verified finalists from the initial position. Finite search limits only affect which candidates we find. For smaller boxes we prepended a turn to previously published starts. If (0,-1) is white, map (x,y) to (-y-1,x) and add the origin as black. The initial left turn and flip leave the original walk translated and rotated after one step. The result is checked from scratch each time.

## Why the tail is permanent

Both verifiers check a full 104-turn block with identical initial and final heading and shift v = (+/-2,+/-2). Write B for the board before the block and C for the board after it. Let U consist of every read position in the block and all its translates by nonnegative multiples of v. Verify B(p) = C(p+v) on U. This forces the next translated block, since the same flips occur in the same order. The comparison propagates by induction since U+v is contained in U. Python compares the finite symmetric difference of the aligned boards against the union of rays. Java walks rays outward beyond a square containing all initial and visited cells. Both check the preceding turn mismatch to recover the least onset and exclude periods dividing 8 or 52. Every proper divisor of 104 divides one of those numbers.

For Java verification with JDK 21, run

    javac High.java Replay.java
    java -Xmx224m Replay

The Java verification reads results.csv, one row per improved entry. Both methods share the ray argument. No external review has been assumed. The online checker stopped after 400,000 moves on the longest example.

## Reproduce the search

A rerun is optional. Use a fresh copy, since these commands replace the included logs. In Windows PowerShell use ASCII or UTF-8 redirection, for instance pipe to Out-File -Encoding ascii beam.log instead of > beam.log on older Windows PowerShell.

    javac Hunt.java High.java Late.java
    java -Xmx192m Hunt 16 480 0:200 1:100 2:50 3:20 > beam.log
    java -Xmx224m High 48 240 0:200 > large.log
    java -Xmx224m High 24 1240 0:200 > wide.log
    java -Xmx224m Late wide.log beam.log > late.log
    python Score.py

Score.py compares with the stored baseline for the targeted open entries, reconstructs the short prefixes and verifies the selected witnesses. It is a snapshot comparison. For up-to-date records consult the live table.
