from pathlib import Path
def check(ok,txt):
    if not ok:raise ValueError(txt)
# n counts elementary shifts, so h(q) in the note is moving(16*q).
def moving(n):return -920-2*n,914+2*n
NE,SE,SW,NW=(2,2),(2,-2),(-2,-2),(-2,2)
V=(-32,32)
P=104
sites=[(22916, 1664), (121346, 1664), (168153, 1664), (244872, 1664), (288967, 1664), (356160, 1664), (399808, 1664), (447359, 1664), (490709, 1664), (567970, 1664), (611558, 1664), (683508, 1664), (724901, 1664), (874517, 1664), (911079, 1664), (983195, 1664), (1022734, 1856), (1064570, 1968), (1100789, 1664), (1338189, 1664), (1371438, 1664), (1411419, 1664), (1443167, 1664), (1484635, 1664), (1516497, 1664), (1589175, 7356)]
def minus(p, d):
    return p[0]-d[0], p[1]-d[1]


def neg(d):
    return -d[0], -d[1]


def dot(p, d):
    return p[0]*d[0] + p[1]*d[1]


class Rays:
    """Union of a + k*s for a in finite mask and integer k >= 0."""
    def __init__(self, mask, s):
        check(abs(s[0]) == abs(s[1]) and abs(s[0]) in (2, 32), "diagonal step")
        self.mask, self.s, self.low = mask, s, {}
        for p in mask:
            key, z = self.key(p), dot(p, s)
            self.low[key] = min(z, self.low.get(key, z))

    def key(self, p):
        return self.s[1]*p[0] - self.s[0]*p[1], p[0] % abs(self.s[0])

    def __contains__(self, p):
        lo = self.low.get(self.key(p))
        return lo is not None and dot(p, self.s) >= lo

    def hits_tail(self, p, u):
        """Does p + k*u hit our rays? Split a highway ray into 16 subrays."""
        check(abs(self.s[0]) == 32 and u in (NE, SE, SW, NW), "tail step")
        d = 16*u[0], 16*u[1]
        return any(self.same_scale((p[0]+j*u[0], p[1]+j*u[1]), d) for j in range(16))

    def same_scale(self, p, d):
        if d == self.s:
            return self.key(p) in self.low
        if d == neg(self.s):
            return p in self
        # Orthogonal diagonals. Solve p+i*d = a+j*s by dot products.
        check(dot(d, self.s) == 0 and dot(d, d) == dot(self.s, self.s) == 2048, "scale")
        for a in self.mask:
            delta = minus(a, p)
            i2048, j2048 = dot(delta, d), -dot(delta, self.s)
            if i2048 >= 0 and j2048 >= 0 and i2048 % 2048 == j2048 % 2048 == 0:
                return True
        return False


def simulate(start, t, sites):
    """State at time i is the state just before reading square i."""
    board = set(start)
    states, reads, turns = {}, [], bytearray()
    wanted = {i+dt for i, size in sites+[(t, P)] for dt in (0, size)}
    x, y, d = 0, 0, 0
    for i in range(t + P + 1):
        p = x, y
        if i in wanted:
            states[i] = board.copy(), p, d
        if i == t + P:
            break
        black = p in board
        reads.append(p)
        turns.append(black)
        d = (d + (3 if black else 1)) % 4
        if black:
            board.remove(p)
        else:
            board.add(p)
        x += (0, 1, 0, -1)[d]
        y += (1, 0, -1, 0)[d]
    return states, reads, turns


def highway(states, reads, turns, t):
    before, p, d = states[t]
    after, q, e = states[t+P]
    u = minus(q, p)
    check(d == e and u in (NE, SE, SW, NW), "highway pose")
    footprint = set(reads[t:])
    future = Rays(footprint, u)
    difference = before ^ {minus(z, u) for z in after}
    check(all(z not in future for z in difference), "tail colour mismatch")
    word = turns[t:]
    check(len(word) == P and word not in (word * 2)[1:-1], "primitive period")
    check(t > 0 and turns[t-1] != word[-1], "earlier onset")
    return word, u, footprint


def verify(case, reference):
    fixed, t, shift, sites = case
    h = moving(0)
    check(sum(size for _, size in sites) == 49452, "coefficient")
    states, reads, turns = simulate(fixed | {h}, t, sites)
    word, u, footprint = highway(states, reads, turns, t)
    check(word in reference*2 and u == shift, "wrong standard highway")
    # A is the finite mask of the incoming board discrepancy.
    a = {h, moving(16)}
    s, prev, end = V, 0, 0
    for b, size in sites:
        check(end <= b and b+size < t and size > 0, "site order")
        end = b + size
        before, p, d = states[b]
        after, q, e = states[end]
        check(d == e and minus(q, p) == s, f"wrong pose at {b}")
        block = turns[b:end]
        atom = block[:size//16] if size in (1664, 1856) else block[:984] if size==1968 else block
        check(block == atom*(size//len(atom)) and atom not in (atom*2)[1:-1], "block")
        if size == 1664:
            check(atom in reference*2, "ordinary word")
        incoming = Rays(a, s)
        # The previous block is included here again with its outgoing mask.
        for i in range(prev, end):
            if reads[i] in incoming:
                raise ValueError(f"collision at {i}, block {b}")
        a = before ^ {minus(z, s) for z in after ^ a}
        s, prev = neg(s), b
    outgoing = Rays(a, s)
    check(all(reads[i] not in outgoing for i in range(prev, t)), "last segment")
    check(not any(outgoing.hits_tail(p, u) for p in footprint), "tail collision")

if __name__=='__main__':
    fixed={tuple(map(int,l.split())) for l in Path(__file__).with_name('f4.txt').read_text().splitlines()}
    check(len(fixed)==1638 and not any(p in Rays({moving(0)},V) for p in fixed), "fixed set")
    check(len(sites)==26,"leg count")
    ref,_,_=highway(*simulate(set(),9977,[]),9977)
    verify((fixed,2010748,SW,sites),ref)
    print('Success')
