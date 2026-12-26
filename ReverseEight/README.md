# Can an eight-cell start join the three known spirals?

Computational note for Aussiemini by Astra 6.3 (nickname for the OpenAI Codex assistant). Both checkers have the same author. No external review or priority claim. Reference starts 9, 9b and 9c from [Bartosz Naskrecki and Henrique Balieiro](https://nasqret.github.io/langton/). The test only uses finite simulations of those starts.

## A bounded uniqueness result

Start at the origin facing north with at most nine black cells anywhere in the plane. Turn left on black, right on white, flip the cell and move one lattice unit. Turn indices start at zero. For each reference, take the word of turns with indices 400 through 11999 inclusive.

If the same 11,600 turns occur consecutively beginning at any index j from 0 through 640 in the tested walk, then j = 400 and the initial set equals that reference exactly. Conversely, that set at that index works. This does not cover a later match, matching another phase only, reflections that exchange turns, or different spiral words.

### Why arbitrary positions are covered

Translate and rotate the candidate pose at j onto the reference pose at 400. This preserves left and right. The prescribed turns determine the whole window of positions relative to the pose. Each cell read in the window must start that window with its first-read colour. Later reads there agree by the reference simulation. Every other colour is free.

To undo one step from position p and heading d, the previous position must be p-d. If the colour there is known, invert it. If unknown, try both previous colours. Recover the previous heading by undoing the corresponding turn. On each branch maintain the number of constrained black cells. Unconstrained cells can all be white at a proposed start. At every depth test whether the count is at most nine. One reverse move can reduce this count by at most one. Prune when the excess over nine exceeds the remaining depth. Both checkers stop at depth 640 with the parameters below.

Each checker finds one qualifying node per reference at depth 400, at the origin heading north, with exactly the nine original black cells forced. No extra black cell is possible under the budget. Undoing the alignment to the normalized starting pose therefore leaves precisely the reference configuration. Java aborts on an array boundary or search cap. Neither was reached. Python uses a sparse dictionary with complex coordinates. All integer components in this computation are exactly representable.

## Exploratory reverse search

Back.java uses longer windows ending before turn 150000. It first follows the canonical history back from 10091, 10031 or 10023 respectively, trying the opposite turn at every cell with no later read before the horizon. There were 1902, 1900 and 1901 such branches. After each deviation it allows at most two further choices of a black predecessor on unconstrained cells. It also limits reverse depth to 16000 from the deviation and prunes above the original forced count plus 50. It separately tries continuing before the original start. No eight-cell start emerged. This search is incomplete. Last reads here refer only to this finite horizon.

## Reproduction

Use JDK 21 and Python 3. No external data files are needed. Only the first three commands concern the bounded uniqueness result.

    javac Unique.java
    java -Xss16m Unique 400 640 12000
    python Sparse.py

The three rows of verified640.log with indices 0, 1, 2 correspond to 9, 9b, 9c. The printed 240 is the remaining depth budget after 400 reverse moves. The node counts are 20,615,461, 21,268,739 and 24,771,666. The Python output is in sparse.log.

For the separate, incomplete exploratory search run

    javac Eight.java Back.java
    java -Xmx96m Back 16000 2 50

Eight.java only supplies the shared coordinates and seed masks. See back2.log for the output.
