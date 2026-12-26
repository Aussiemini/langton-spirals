"""One moving black square in Langton's ant. Python 3.9+, standard library.
Run  python HighwayDelays.py  to check every entry. See highway-delays.md for the
induction, conventions and credits. No large-n sampling in this checker.
"""
from typing import NamedTuple

P = 104
SE, SW, NE, NW = (2, -2), (-2, -2), (2, 2), (-2, 2)


class Case(NamedTuple):
    fixed: tuple
    h: tuple
    v: tuple
    onset: int
    shift: tuple
    sites: tuple


# Larger examples. Use u=x+y and w=x-y until the final rotation.
# Each launch begins facing east. A highway advances by (4,0) in (u,w).
# A returning ant begins its connector at u=-582 facing west.
SEED = ((2, 4), (1, 2), (0, 4), (0, 0), (1, 5), (1, 1), (2, 0),
        (0, 6), (2, 3), (-1, 3), (0, 5), (1, 0), (-1, 2))
LAUNCHES = ((0, 0), (-34, 0), (-50, 2), (36, 2), (74, 0),
            (-116, 0), (-22, 0), (96, 0), (142, 0))
RETURNS = (-74, 16, -88, 52, -104, -142, 106, 126)
LONG = (7524, 73610, 88073, 132448, 144199, 179048, 190352,
         205559, 216565, 261482, 272726, 312332, 321381, 438653,
         442874, 463429, 467665)


def connected(last_lane):
    """Build the fixed cells for cases 1664 and 1768."""
    launches = LAUNCHES[:-1] + ((last_lane, 0),)

    def xy(u, w):
        return (u+w)//2, (u-w)//2

    fixed = set()
    for w, phase in launches:
        x, y = xy(-580+phase, w)
        fixed.update((x+p, y+q) for p, q in SEED)

    # Every horizontal connector uses its own level u. The two-step
    # pieces SW and NE change u by -2 and +2. SE and NW change w by
    # +2 and -2. Where paths intersect, successive visits must turn
    # opposite ways, since each visit flips the colour.
    last, black = {}, set()
    for i, (w, phase) in enumerate(launches[1:]):
        a, level = RETURNS[i]+2, -590-6*i
        path = ('SW' * ((-582-level)//2)
                + ('SE' if a < w else 'NW') * (abs(a-w)//2)
                + 'NE' * ((-580+phase-level)//2))
        x, y = xy(-582, a)
        d = 3
        for direction in path:
            e = 'NESW'.index(direction)
            left = (d-e) % 4 == 1
            p = x, y
            if (d-e) % 2 != 1 or p in fixed or last.get(p) == left:
                raise ValueError('invalid crossing')
            if p not in last and left:
                black.add(p)
            last[p] = left
            x += (0, 1, 0, -1)[e]
            y += (1, 0, -1, 0)[e]
            d = e
        if (x, y) != xy(-580+phase, w) or d != 1:
            raise ValueError('bad launch')
    # Rotate by 90 degrees counterclockwise and put the first launch at (0,0).
    return tuple(sorted((-y-290, x+290) for x, y in fixed | black))


B = ((2, 7), (4, 4), (5, 8), (6, 11))
C = B + ((-19, -46),)
D = C + ((-45, 28), (-42, -16))
E = D + ((-93, 51), (-108, 1))
F = E + ((-40, -115), (-38, -119))
G = F + ((-31, -140), (-43, -137))
S = (33011, 99063, 117009, 159782, 185096, 216838, 273176, 287605)
R = (35299, 103639, 123873, 168934, 196536, 230566, 289192, 305909,
     366945, 410172, 439481, 475734)
CASES = {
    "416": Case(((9, 17),), (-57, -38), SW, 78376, NW,
                (11917, 65100, 73262, 74568)),
    "520": Case(((-5, 0), (5, 0)), (108, -130), SE, 162425, NE,
                (32664, 89236, 96210, 129429, 150205)),
    "520b": Case(B + ((-32, 32),), (-148, -117), SW, 140128, SE,
                 (24899, 82839, 92673, 127334, 131673)),
    "624": Case(((-11, -5), (-11, -15)), (98, -122), SE, 166320, SW,
                (28580, 84751, 88994, 122004, 129673, 153511)),
    "624b": Case(C, (-166, -135), SW, 219332, SE,
                (25835, 84711, 95481, 131078, 149216, 173782)),
    "728": Case(C + ((-33, -88),), (-212, -181), SW, 217421, SW,
                (28227, 89495, 102657, 140646, 161176, 188134, 202759)),
    "832": Case(D, (-266, -235), SW, 290875, NW,
                (31035, 95111, 111081, 151878, 175216, 204982, 259344, 271797)),
    "936": Case(D + ((-76, 28),), (-304, -273), SW, 345806, SE, S + (300488,)),
    "1040": Case(E, (-304, -273), SW, 428393, NE, S + (346353, 387292)),
    "1144": Case(D + ((-52, 46), (-60, -32)), (-304, -273), SW, 475318, NW,
                 S + (370241, 411180, 426203)),
    "1248": Case(F, (-332, -301), SW, 499492, SE,
                 (34467, 101975, 121377, 165606, 192376, 225574, 283368, 299253,
                  359457, 401852, 430329, 465750)),
    "1352": Case(F + ((-27, -131),), (-348, -317), SW, 593217, SE, R + (546693,)),
    "1456": Case(G, (-348, -317), SW, 692066, NW, R + (541057, 655607)),
    "1560": Case(G + ((-119, 14),), (-364, -333), SW, 747674, SE,
                 (36131, 105303, 126369, 172262, 200696, 235558, 295016, 312565,
                  374433, 418492, 448633, 485718, 551873, 667255, 672875)),
    "1664": Case(connected(200), (-298, 292), NW, 465710, NW, LONG[:-1]),
    "1768": Case(connected(142), (-298, 292), NW, 542317, NE, LONG),
}


def check(ok, why):
    if not ok:
        raise ValueError(why)


def minus(p, q):
    return p[0] - q[0], p[1] - q[1]


def neg(s):
    return -s[0], -s[1]


def dot(p, q):
    return p[0] * q[0] + p[1] * q[1]


class Rays:
    """All a+j*s with a in mask and j a nonnegative integer."""

    def __init__(self, mask, s):
        check(s in (SE, SW, NE, NW), "unexpected ray step")
        self.mask, self.s = mask, s
        self.low = {}
        for p in mask:
            k, z = self.key(p), dot(p, s)
            self.low[k] = min(z, self.low.get(k, z))

    def key(self, p):
        return self.s[1]*p[0] - self.s[0]*p[1], p[0] % 2

    def __contains__(self, p):
        lo = self.low.get(self.key(p))
        return lo is not None and dot(p, self.s) >= lo

    def hits_ray(self, p, u):
        """Does p+j*u meet our rays? Both step vectors are diagonal."""
        if u == self.s:
            return self.key(p) in self.low
        if u == neg(self.s):
            return p in self
        # Perpendicular. Solve p+j*u = a+k*s by dot products.
        for a in self.mask:
            r = minus(a, p)
            j8, k8 = dot(r, u), -dot(r, self.s)
            if j8 >= 0 and k8 >= 0 and j8 % 8 == k8 % 8 == 0:
                return True
        return False


def simulate(start, onset, sites):
    """Run just the anchor and save states immediately before selected moves."""
    board = set(start)
    states, reads, turns = {}, [], bytearray()
    wanted = {i + dt for i in (*sites, onset) for dt in (0, P)}
    x, y, d = 0, 0, 0
    for i in range(onset + P + 1):
        if i in wanted:
            states[i] = (board.copy(), (x, y), d)
        if i == onset + P:
            break
        p = x, y
        reads.append(p)
        black = p in board
        turns.append(black)
        d = (d + (-1 if black else 1)) % 4
        if black:
            board.remove(p)
        else:
            board.add(p)
        x += (0, 1, 0, -1)[d]
        y += (1, 0, -1, 0)[d]
    return states, reads, turns


def block(states, b):
    before, p, d = states[b]
    after, q, e = states[b + P]
    s = minus(q, p)
    check(d == e and s in (SE, SW, NE, NW), f"bad block at {b}: {s}, {d}, {e}")
    return before, after, s


def highway(states, reads, turns, onset):
    before, after, u = block(states, onset)
    footprint = set(reads[onset:])
    future = Rays(footprint, u)
    difference = before ^ {minus(p, u) for p in after}
    check(all(p not in future for p in difference), "tail colour mismatch")
    word = turns[onset:]
    check(len(word) == P and word not in (word * 2)[1:-1], "period")
    check(turns[onset - 1] != word[-1], "earlier onset")
    return word, u, footprint


def verify(case, reference):
    fixed, h, v, t, expected, sites = case
    check(len(set(fixed)) == len(fixed), "duplicate fixed square")
    moving = Rays({h}, v)
    check(all(p not in moving for p in fixed), "moving square collision")
    states, reads, turns = simulate(set(fixed) | {h}, t, sites)
    word, u, footprint = highway(states, reads, turns, t)
    check(word in reference * 2 and u == expected, f"final highway {u}")
    a = {h, (h[0] + v[0], h[1] + v[1])}
    s, prev = v, 0
    for b in sites:
        check(prev + P <= b and b + P < t, "site order")
        before, after, delta = block(states, b)
        check(s == delta, f"wrong displacement at {b}")
        check(turns[b:b + P] in reference * 2, f"wrong word at {b}")
        incoming = Rays(a, s)
        for i in range(prev, b + P):
            if reads[i] in incoming:
                raise ValueError(f"collision at {i}, block {b}")
        a = before ^ {minus(p, s) for p in after ^ a}
        s, prev = neg(s), b
        # The next interval begins at b, so this block is checked both ways.
    outgoing = Rays(a, s)
    check(all(reads[i] not in outgoing for i in range(prev, t)), "last prefix")
    check(all(not outgoing.hits_ray(p, u) for p in footprint), "infinite tail")


def main():
    ref, _, _ = highway(*simulate(set(), 9977, ()), 9977)
    for name, case in CASES.items():
        check(int(name.rstrip("b")) == P * len(case.sites), "case label")
        verify(case, ref)
        print(f"{name:>5}  {1 + len(case.fixed):2} black   "
              f"T(n) = {case.onset} + {P * len(case.sites)}n   shift {case.shift}")
    print("All finite checks for the induction passed.")


if __name__ == "__main__":
    main()
