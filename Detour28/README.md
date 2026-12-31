# Three thirteen-square covers and a shared 28-move detour

Proposed computer-assisted results for independent checking, 31 December 2026. No priority or minimality claim. We used OpenAI Codex (which we call Astra 6.3) for the analysis, code and tests.

Start at (0,0) facing north. East and north increase x and y. Read before moving, from time zero. Turn right on white and left on black, flip, then move. A cover reads every square of the plane. All unlisted squares start white.

Use Payden Miller's M and Oliver Boersma's O3 as in [the five covers and fold argument](https://github.com/Aussiemini/langton-spirals/tree/69c0fa5deae56cf815614c40b1ca865320aa4745/Core8plus4). The visit-list method is due to Benjamin Gundersen. Thanks to blueprint202609 for the idea of combining detours.

    C = {(-3,-2),(-4,-2),(-5,-1),(-3,1),(-9,-6),(-8,-7),(-7,-8),(-6,-7),(-6,-6)}
    X = (9,-2)       Y = (7,-6)
    B = C union {(-4,8),(2,9),(-2,8)}
    H = C union {(-3,9),(-1,10),(-2,10)}
    M = B union {(4,1)}      O3 = H union {X}

## Three starts

| Start | Candidate time | Reference and time | Different colours at join |
|---|---:|---|---:|
| B plus X | 3758 | M at 3722 | 30 |
| B plus Y | 3786 | M at 3722 | 36 |
| H plus Y | 3798 | O3 at 3770 | 12 |

Run **python Check.py** in this directory with assertions enabled. Lifetime29.py adapts the previous fold checker to return lifetime counts. Check.log is sample output.

At each join the pose agrees. Let V be the reference visit counts before the join, U the candidate counts before arrival and F the lifetime reference counts. Every differing square z satisfies F(z) = V(z). Thus a first future disagreement is impossible. Every reference prefix square satisfies F(z) - V(z) + U(z) > 0. All other squares have a reference visit in the common future. This proves coverage given the reference fold certificates, without extrapolating a finite simulation. The checker uses direct dictionary lookups so an unavailable lifetime count fails the check.

## How 28 arises

Compare X and Y on the same base. Each letter below denotes a block of reads including positions, headings and colours. P, Q and R are common within each pair. Their lengths differ between pairs.

    X walk    P   [8]   Q   [29]   R          common future
    Y walk    P         Q   [61]   R   [4]    common future

| Base | P | Q | R | X resumes | Y resumes |
|---|---:|---:|---:|---:|---:|
| B | 1813 | 961 | 919 | 3730 | 3758 |
| H | 1821 | 1025 | 887 | 3770 | 3798 |

Each bracketed block is identical across the two bases, including its absolute coordinates. See Check.log for the turn words. The last four left turns form a square. The net delay is -8 + (61 - 29) + 4 = 28. The X and Y walks resume at (9,-3) facing north and differ there on precisely

    (5,-6) (5,-5) (6,-7) (6,-5) (6,-4) (6,-2)
    (7,-7) (7,-4) (7,-3) (8,-4) (8,-3) (9,-4)

None is read again. On B the two walks travel another 28 moves together before the stated join to M. On H the X walk is O3 itself. The common future is specific to each pair. We do not claim this substitution works on arbitrary backgrounds. Whether twelve black squares suffice remains open.
