from collections import defaultdict
from itertools import product

if not __debug__:
    raise SystemExit("Please run with assertions enabled (no -O).")

SHIFT = (4,0)
BANDS = ((-20,10),(-16,16))
SECTORS = tuple(product((-4, 0, 4), repeat=2))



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


def geometry(lap, PLAN, length0, x0):
    """Prove W_(m+1)(z) = W_m(F(z)) for all m >= 0 for the proposed laps.

    W is the ordered string of turns made on one cell. In sector s, F(z)=z-s.
    Compare lap m translated by s with lap m+1, restricted to that sector.
    At each segment the initial point moves by u and the end by v per lap.
    A trace includes the cell read before each move, excluding the endpoint.
    """
    assert len(lap) == (length0+1)
    assert lap[0][:2] == ((x0, 6), (1, 0))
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
    assert i == length0 and u == SHIFT and sum(k for _, k, _ in PLAN) == 16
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

CORE = {(-3,-2),(-4,-2),(-5,-1),(-3,1),(-9,-6),(-8,-7),(-7,-8),(-6,-7),(-6,-6)}
A = CORE | {(-3,9),(9,-2),(-1,14),(-1,15)}
M = CORE | {(4,1),(-4,8),(2,9),(-2,8)}
E = CORE | {(9,-2),(0,6),(4,1)}


def check(seed, name):
    global BANDS
    if seed == E:
        BANDS = ((-20, 10), (-16, 16))
        x0, length = 53, 7736
        growth = [1,2,2,1,1,1,1,2,2,1,1,1]
    else:
        BANDS = ((-20, 18), (-16, 16))
        x0, length = 33, 5224
        growth = [1,1,1,2,1,1,1,1,1,1,2,1,1,1]
    tr = list(walk(seed, 150000))
    t = next(i for i,row in enumerate(tr) if row[:2] == ((x0,6),(1,0)))
    lap = tr[t:t+length+1]
    starts = []
    for same, indices in groupby(range(length+1-32), key=lambda i: lap[i][1:] == lap[i+32][1:]):
        run = list(indices)
        if same and len(run) >= 32:
            starts.append((run[0], (len(run)+32)//32))
    ends = [i for i,a in starts[1:]] + [length]
    assert starts[0][0] == 0
    plan = [(a,k,end-i-32*a) for (i,a),k,end in zip(starts,growth,ends,strict=True)]
    assert all(a>=2 and length_c>=0 for a,k,length_c in plan)
    geometry(lap, plan, length, x0)
    prefix, base = lists(tr[:t]), lists(lap[:-1])
    r = max(max(map(radius,prefix))+4, max(map(radius,base)))
    assert r >= 25 and all(radius(z)<=r-4 for z in seed)
    assert all(fold(z)!=z for z in base)
    freq = {}
    for z in square(r):
        w = prefix.get(z,())
        p = z
        while p != fold(p):
            w += base.get(p,())
            p = fold(p)
        if w:
            assert w[0] == (z in seed) and all(a!=b for a,b in zip(w,w[1:]))
        freq[z] = len(w)
    gaps = {z for z,n in freq.items() if not n}
    shell = [n for z,n in freq.items() if radius(z)>r-4]
    assert min(shell)>0
    print(name, 'step',t,'radius',r,'gaps',sorted(gaps))
    print('Plan (copies, growth, connector length)',plan)
    if seed == E:
        assert gaps == {(-3,3),(-2,9)}
        return
    assert not gaps and r==46 and max(shell)==12
    print('Max visits',max(freq.values()),'origin',freq[0,0],'columns 2 and 3 at y=43',freq[2,43],freq[3,43])

    return tr

b=CORE | {(-3,9),(9,-2)}
seeds=[A,M,b|{(2,14),(1,15)},b|{(1,14),(-3,14)},b|{(-1,10),(-2,10)}]
cuts=[949,324,949,949,373]
if __name__=="__main__":
    traces=[check(g,i) for i,g in enumerate(seeds)]
    assert next(t for t in range(150000) if len({tr[t] for tr in traces})>1)==1231
    for g,tr,j in zip(seeds,traces,cuts):
        first={}
        for t,(p,d,c) in enumerate(tr):
            first.setdefault(p,t)
        assert sorted(first[q] for q in CORE)==[21,24,26,102,165,171,197,199,200]
        before={z for z,_,_ in tr[:j]}
        again={z for z,_,_ in tr[j:50000]}
        assert len(before-again)==21
        print('Checkpoint',j,'pose',tr[j][:2],'free',len(before-again))
    U=set.union(*seeds)-CORE|{(0,6)}
    assert len(U)==15 and len(U|({z for z,_,_ in traces[0][:201]}-CORE)|{(-3,3),(-2,9)})==100
