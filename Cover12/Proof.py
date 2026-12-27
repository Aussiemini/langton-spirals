from collections import Counter, defaultdict
from itertools import product

if not __debug__:
    raise SystemExit("Please run with assertions enabled (no -O).")

SHIFT = (4,0)
BANDS = ((-20,10),(-16,16))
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
    return t0 + 5176*m + 256*m*(m-1)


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
    assert len(lap) == 5177
    assert lap[0][:2] == ((33, 6), (1, 0))
    assert lap[-1][:2] == (add(lap[0][0], SHIFT), lap[0][1])
    word = tuple(c for _, _, c in lap[:32])
    assert sum(word) == 16
    i, u = 0, SHIFT
    for a, k, length in PLAN:
        start = i
        j = i + 32*a
        word=tuple(c for _,_,c in lap[i:i+32]);assert sum(word)==16 and tuple(c for _, _, c in lap[i:j]) == word*a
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
    assert i == 5176 and u == SHIFT and sum(k for _, k, _ in PLAN) == 16
    assert sum(1 - 2*c for _, _, c in lap[:-1]) != 0
    # Thus lap lengths increase by 512 with each new double lap.
    # Added blocks have zero net gain and preserve heading.


def lists(trace):
    table = defaultdict(list)
    for p, _, c in trace:
        table[p].append(c)
    return {p: tuple(w) for p, w in table.items()}


def square(n):
    return product(range(-n, n+1), repeat=2)


# Adapted from our Langton9.py, using Gundersen's ordered visit lists.
from itertools import groupby
import re
def check(initial):
 global PLAN
 trace=list(walk(initial,30000))
 t=next(i for i,v in enumerate(trace) if v[:2]==((33,6),(1,0)))
 lap=trace[t:t+5177]
 starts=[]
 for val,grp in groupby(range(len(lap)-32),key=lambda i:lap[i][1:]==lap[i+32][1:]):
  r=list(grp)
  if val and len(r)>=32:starts.append((r[0],(len(r)+32)//32))
 PLAN=[(a,k,(starts[j+1][0] if j+1<len(starts) else 5176)-i-32*a) for j,((i,a),k) in enumerate(zip(starts,[1,2,2,1,1,1,1,2,2,1,1,1],strict=True))]
 geometry(lap)
 prefix=lists(trace[:t]);base=lists(lap[:-1])
 r=max(max(map(radius,prefix))+4,max(map(radius,base)))
 assert all(radius(z)<=r-4 for z in initial)
 assert not any(fold(z)==z for z in base)
 holes=set()
 for z in square(r):
  w=prefix.get(z,())
  p=z
  while p!=fold(p):
   w+=base.get(p,())
   p=fold(p)
  if not w:holes.add(z)
  else:assert w[0]==(z in initial) and all(a!=b for a,b in zip(w,w[1:])),(z,w)
 assert holes=={(-3,3),(-2,9)}
 print(t,r,holes)
# For radius > r, folding reduces the radius by 4. Neither position has
# prefix reads or initial black colour, and the outer position has no
# lap-zero reads. Its history equals the folded history. The shell
# r-3 through r has no holes, so induction proves coverage outside.
# Alternating colours now ensure all proposed turns occur, by induction.
common={(-3,-2),(-4,-2),(-5,-1),(-3,1),(-9,-6),(-8,-7),(-7,-8),(-6,-7),(-6,-6),(4,1),(0,6)}
check(common)
extras=set()
for line in open('box.log'):
 if line.startswith('OPEN'):
  seed={tuple(map(int,z.split(','))) for z in re.findall(r'\((-?\d+,-?\d+)\)',line)}
  assert len(seed)==12
  assert common < seed
  extras.update(seed-common)
  check(seed)

assert len(extras)==13
print(sorted(extras))
