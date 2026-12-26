"""Langton's ant. Self-contained finite checks for the three nine-cell spirals.

Run with Python 3.9+ and assertions enabled. No downloads or dependencies.
Original starts, lap boundaries and segment parameters from the certificates
https://nasqret.github.io/langton/data/certificates/9.json
https://nasqret.github.io/langton/data/certificates/9b.json
https://nasqret.github.io/langton/data/certificates/9c.json
Starts by Bartosz Naskrecki (9) and Henrique Balieiro (9b, 9c).
The visit-list induction follows Benjamin Gundersen's idea. See also
https://github.com/nasqret/langton/blob/main/tools/fold.py
https://github.com/henriquebalieiro/langton-ant-10-squares

The comments explain how the finite assertions imply the infinite statements.
This is a computer-assisted argument, not a formal proof in Lean.
"""

from collections import Counter, defaultdict
from itertools import product

if not __debug__:
    raise SystemExit("Please run with assertions enabled (no -O).")

COMMON = {(-2, 1), (2, 7), (3, 4), (4, 4), (4, 7), (5, 5), (5, 8)}
# Label, extra black cells, first double lap, additive constant in 4*N+c,
# additional missed squares relative to 9, final black count correction below.
CASES = (
    ("9", {(3, 14), (4, 11)}, 10091, -31, set(), 0),
    ("9b", {(7, 11), (6, 11)}, 10031, -29, {(6, 13), (4, 14)}, 16),
    ("9c", {(5, 10), (5, 14)}, 10023, -30, {(4, 14)}, -8),
)

# In double lap m the segment is V^(a+k*m) followed by a fixed word of length l.
PLAN = [(6, 2, 211), (6, 2, 62), (2, 0, 69), (6, 2, 203), (6, 2, 191),
        (6, 2, 203), (6, 2, 134), (1, 0, 181), (8, 2, 211), (6, 2, 343)]
SHIFT = (-4, 4)
BANDS = ((2, 6), (-5, 9))
SECTORS = tuple(product((-4, 0, 4), repeat=2))
R = 34


def add(p, u, k=1):
    return p[0] + k*u[0], p[1] + k*u[1]


def radius(p):
    return max(map(abs, p))


def fold(p):
    return tuple(x+4 if x < lo else x-4 if x >= hi else x
                 for x, (lo, hi) in zip(p, BANDS))


def turn(d, left):
    x, y = d
    return (-y, x) if left else (y, -x)


def walk(initial, steps):
    black = set(initial)
    p, d = (0, 0), (0, 1)
    for _ in range(steps):
        left = p in black
        yield p, d, left
        black.symmetric_difference_update({p})
        d = turn(d, left)
        p = add(p, d)


def time(t0, m):
    return t0 + 3504*m + 256*m*(m-1)


def outside(p, shift, speed, sector, axis):
    """p+shift+m*speed stays outside the sector on this axis for m >= 0."""
    x, v, s = p[axis]+shift[axis], speed[axis], sector[axis]
    lo, hi = BANDS[axis]
    lower = {-4: None, 0: lo, 4: hi}[s]
    upper = {-4: lo, 0: hi, 4: None}[s]
    return ((lower is not None and x < lower and v <= 0) or
            (upper is not None and x >= upper and v >= 0))


def excluded(p, shift, speed, sector):
    return any(outside(p, shift, speed, sector, axis) for axis in (0, 1))


def geometry(lap):
    """Prove W_(m+1)(z) = W_m(F(z)) for all m >= 0 for the proposed laps.

    W is the ordered string of turns made on one cell. In sector s, F(z)=z-s.
    Compare lap m translated by s with lap m+1, restricted to that sector.
    At each segment the initial point moves by u and the end by v per lap.
    A trace includes the cell read before each move, excluding the endpoint.
    """
    assert len(lap) == 3505
    assert lap[0][:2] == ((-24, 15), (-1, 0))
    assert lap[-1][:2] == (add(lap[0][0], SHIFT), lap[0][1])
    word = tuple(c for _, _, c in lap[:32])
    assert sum(word) == 16
    i, u = 0, SHIFT
    for a, k, length in PLAN:
        start = i
        j = i + 32*a
        assert tuple(c for _, _, c in lap[i:j]) == word*a
        assert lap[i][1] == lap[i+32][1] == lap[j][1]
        delta = tuple(b-a0 for a0, b in zip(lap[i][0], lap[i+32][0]))
        assert sorted(map(abs, delta)) == [0, 4]
        assert lap[j][0] == add(lap[i][0], delta, a)
        v = add(u, delta, k)
        assert u in SECTORS and v in SECTORS
        if k:
            along = 0 if delta[0] else 1
            across = 1 - along
            for s in SECTORS:
                if s[across] != u[across]:
                    # All copies have the same transverse coordinates.
                    for p, _, _ in lap[i:i+32]:
                        for offset in (u, s):
                            assert outside(p, offset, u, s, across)
                    continue
                # Block h in the translated old run coincides with h+q in
                # the new run. The unmatched ends must miss this sector.
                q = (s[along] - u[along]) // delta[along]
                tail = k - q
                assert add(u, delta, q) == s and add(s, delta, tail) == v
                assert abs(q) + abs(tail) <= a
                for p, _, _ in lap[i:i+32*abs(q)]:
                    assert excluded(p, u if q > 0 else s, u, s)
                for p, _, _ in lap[j-32*abs(tail):j]:
                    assert excluded(p, v if tail > 0 else s, v, s)
            start = j
        # The connector, including an entire constant run if k=0, moves
        # rigidly by v. In sector v the two traces coincide. Else neither
        # trace reaches the sector, as witnessed by a separating coordinate.
        for s in SECTORS:
            if s != v:
                for p, _, _ in lap[start:j+length]:
                    assert excluded(p, v, v, s) and excluded(p, s, v, s)
        i, u = j+length, v
    assert i == 3504 and u == SHIFT and sum(k for _, k, _ in PLAN) == 16
    assert sum(1 - 2*c for _, _, c in lap[:-1]) == 232
    # Thus lap lengths increase by 512 and each gains 232 black cells.
    # Added blocks have zero net gain and preserve heading.


def lists(trace):
    table = defaultdict(list)
    for p, _, c in trace:
        table[p].append(c)
    return {p: tuple(w) for p, w in table.items()}


def square(n):
    return product(range(-n, n+1), repeat=2)


def shell(n):
    for x in range(-n, n+1):
        yield x, n
        yield x, -n
    for y in range(1-n, n):
        yield n, y
        yield -n, y


# The following decomposition is common to all three, with the small
# additions in CASES. Each ray includes its first point (index j=0).
SINGLES = {(-6, 1), (0, 6), (1, -7), (11, 2)}
RAYS = [((-7, 1), (-2, -2)), ((-1, -6), (2, -2)), ((12, 2), (2, 2))]
RAYS += [(p, (-2, 2)) for p in [(0, 7), (3, 9), (3, 10), (2, 16), (4, 15)]]


def holes(n, extra):
    result = {p for p in SINGLES | extra if radius(p) <= n}
    for p, v in RAYS:
        while radius(p) <= n:
            assert p not in result and radius(add(p, v)) == radius(p) + 2
            result.add(p)
            p = add(p, v)
    return result


def check_case(label, extra, t0, c, added, colour_delta):
    initial = COMMON | extra
    trace = list(walk(initial, time(t0, 1)+1))
    geometry(trace[t0:])
    prefix = lists(trace[:t0])
    base = lists(trace[t0:-1])
    assert max(map(radius, prefix)) == 30
    assert max(map(radius, base)) == 34
    assert not any(fold(z) == z for z in base)

    def history(z):
        seq = prefix.get(z, ())
        while fold(z) != z:
            seq += base.get(z, ())
            z = fold(z)
        return seq

    H = {}
    for z in square(R):
        w = history(z)
        if w:
            assert w[0] == (z in initial)
            assert all(a != b for a, b in zip(w, w[1:]))
        H[z] = len(w)

    # Outside Q_34, r(F(z)) = r(z)-4 >= 31. In particular z and F(z)
    # are initially white and neither has prefix visits. Lap zero misses z.
    # This gives equality of the entire histories at z and F(z). It proves
    # alternation everywhere. Induction over time now shows every prescribed
    # turn is the actual turn, because only earlier reads at z affect its colour.
    assert max(H.values()) == 23
    assert {z for z in H if H[z] == 23} == {(5, 3)}
    assert max(H[z] for z in H if radius(z) >= 31) == 12
    assert {z for z in H if H[z] == 0} == holes(R, added)

    # Each ray at radius >= 31 has both coordinate magnitudes >= 12
    # (largest possible difference 19). There the only preimage under
    # F is four units farther out in each coordinate, two indices ahead.
    # From radius 35 on, folding takes each ray point two indices back.
    for p, v in RAYS:
        while radius(p) < 31:
            p = add(p, v)
        assert 31 <= radius(p) <= 32
        assert all(x*d > 0 and abs(x) >= 12 for x, d in zip(p, v))
        assert fold(add(p, v, 2)) == p
    assert sorted(radius(p) % 2 for p, v in RAYS) == [0]*4 + [1]*4
    for n in range(14, 35):
        assert len(holes(n, added)) == 4*n+c

    # Stronger result. The histogram for radius n+4 equals the histogram
    # at n plus the values at the points with additional preimages.
    # Each end of each fixed interval contributes four extra preimages
    # counted with multiplicity. The two x strips coincide, so count both.
    def duplicates(n):
        for s in (-n, n):
            for i in range(4):
                yield (2+i, s)
                yield (2+i, s)
                yield (s, -5+i)
                yield (s, 5+i)

    def rings(n):
        return Counter(H[z] for z in shell(n))

    gain = Counter({2: 8, 4: 16, 6: 8})
    for n in range(31, 35):
        assert Counter(fold(z) for z in shell(n+4)) == Counter(shell(n)) + Counter(duplicates(n))
        assert Counter(H[z] for z in duplicates(n)) == gain
    # For every larger n, the narrow coordinate of each duplicate is
    # fixed by the fold. Its wide coordinate moves in by four. Hence
    # the gain repeats for all n>=31. Check the earlier rings directly.
    for n in range(16, 31):
        assert rings(n+4) == rings(n) + gain
    for n in range(15, 35):
        black = sum((H[z] + (z in initial)) % 2 for z in square(n))
        assert black == 42*n + (-273, -275, -274, -273)[n % 4] + colour_delta

    # The sum of the odd histogram entries on four consecutive outer
    # rings is 168. Since the increments are even-visit bins only, every
    # future group of four rings adds exactly 168 permanently black cells.
    assert sum(H[z] % 2 for n in range(31, 35) for z in shell(n)) == 168
    # At time T_m the inner box of radius 4m-10 has settled for m>=3:
    # m folds take it into the fixed rectangle. All currently black cells
    # lie within radius 4m+30, by the lap recurrence. Thus the number of
    # currently black cells with no future visit is 168m+O(1), by squeezing.
    # It is nondecreasing between successive boundaries. Total black cells
    # number 232m+O(1) even mid-lap, since all added 32-turn blocks balance.
    # The ratio therefore tends to 168/232 = 21/29 as time tends to infinity.

    # Separate direct simulation check. Ten folds suffice for Q_34.
    for z in H:
        p = z
        for _ in range(10):
            p = fold(p)
        assert fold(p) == p
    direct = Counter(p for p, _, _ in walk(initial, time(t0, 10)) if radius(p) <= R)
    assert all(direct[z] == H[z] for z in H)
    print(f"{label}: 4*N{c:+d} missed for N >= 14. Maximum 23 only at (5,3).")
    print(f"  {len(holes(R, added))} missed in Q_34. All {len(H)} counts checked.")
    return trace, H


def main():
    results = [check_case(*case) for case in CASES]
    # The three ant walks eventually coincide after aligning their clocks.
    # The differing cells at the common pose are never read again on walk 9.
    # This implies equality of the remaining infinite position/heading paths.
    def snapshot(initial, trace, t):
        black = set(initial)
        for p, _, _ in trace[:t]:
            black.symmetric_difference_update({p})
        return trace[t][:2], black

    ref, H = results[0]
    counts = Counter(p for p, _, _ in ref[:4355])
    pose, black = snapshot(COMMON | CASES[0][1], ref, 4355)
    assert pose == ((6, 15), (-1, 0))
    for i, t, size in [(1, 4295, 30), (2, 4287, 14)]:
        trace, other_h = results[i]
        where, board = snapshot(COMMON | CASES[i][1], trace, t)
        diff = black ^ board
        assert pose == where and len(diff) == size
        assert all(H[p] == counts[p] for p in diff)
        assert ref[4355:] == trace[t:]
        assert max(radius(z) for z in H if H[z] != other_h[z]) <= 15
    assert ref[4354][2] != results[1][0][4294][2]
    print("Common future path from 4355 / 4295 / 4287, respectively.")
    print("Shell gain from n to n+4 for n >= 16: 8 twice, 16 four times, 8 six times.")
    print("Limiting densities: 1/4, 1/2, 1/4. Settled share of black cells: 21/29.")


if __name__ == "__main__":
    main()
