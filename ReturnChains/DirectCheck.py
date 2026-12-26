"""Adapted from Aussiemini's MIT-licensed Direct.py and Crosscheck.py."""
from pathlib import Path
from core import sites
import sys
def check(condition, message):
    if not condition:
        raise ValueError(message)


def verify(start, t, reference=None):
    """Check the first move of the infinite 104-turn tail is exactly t (0-based)."""
    check(t >= 0, "negative onset")
    board = set(start)
    x, y, dx, dy = 0, 0, 0, 1
    prefix = bytearray()
    previous = None
    for _ in range(t):
        p = x, y
        previous = p in board
        prefix.append(previous)
        if previous:
            board.remove(p)
            dx, dy = -dy, dx
        else:
            board.add(p)
            dx, dy = dy, -dx
        x, y = x + dx, y + dy

    x0, y0, dx0, dy0 = x, y, dx, dy
    footprint, odd, word = set(), set(), ""
    for _ in range(104):
        p = x, y
        footprint.add(p)
        black = (p in board) != (p in odd)
        odd.symmetric_difference_update((p,))
        word += "L" if black else "R"
        dx, dy = (-dy, dx) if black else (dy, -dx)
        x, y = x + dx, y + dy
    u, v = x - x0, y - y0
    check((dx, dy) == (dx0, dy0) and abs(u) == abs(v) == 2, "bad displacement")
    check(t == 0 or previous != (word[-1] == "L"), "tail starts earlier")
    check(word not in (word * 2)[1:-1], "shorter period")
    if reference is not None:
        check(word in reference * 2, "not the standard turn cycle")

    # Along a line of slope v/u, x parity selects a displacement class.
    # Signed x increases by 2 each block. Future reads occupy exactly the
    # half-lines starting at the least signed x of each footprint class.
    # For their colours C at time t to recur after translation we need
    # C(q) = C(q+(u,v)) XOR odd(q+(u,v)) for every q on these half-lines.
    # Since C is finitely supported, C(q) must be the parity of *all* odd
    # footprint sites strictly ahead. Construct that unique required set,
    # then compare it to the actual board restricted to future reads.
    def key(p):
        return v * p[0] - u * p[1], p[0] % 2

    direction = u // 2
    low = {}
    for p in footprint:
        z = direction * p[0]
        low[key(p)] = min(z, low.get(key(p), z))
    expected = set()
    for px, py in odd:
        stop = low[key((px, py))]
        while direction * px > stop:
            px, py = px - u, py - v
            expected.symmetric_difference_update(((px, py),))
    actual = {p for p in board if key(p) in low and direction * p[0] >= low[key(p)]}
    check(actual == expected, "tail fails the exact colour test")
    return word, (u, v), prefix



if __name__ == "__main__":
    standard,_,_=verify(set(),9977)
    fixed={tuple(map(int,l.split())) for l in Path(__file__).with_name("f4.txt").read_text().splitlines()}
    for q in [0]+(list(map(int,sys.argv[1:])) or [1,2,5,9,20,50]):
        check(q>=0, "negative index")
        t=2010748+49452*q
        word,shift,p=verify(fixed | {(-920-32*q,914+32*q)},t,standard)
        check(shift==(-2,-2),"shift")
        if q==0:
            anchor=p
            tail=word
        expected=bytearray()
        last=0
        for b,size in sites:
            expected+=anchor[last:b]+anchor[b:b+size]*q
            last=b
        expected+=anchor[last:]
        check(p==expected and word==tail,"turn mismatch")
        print("OK",q,t,shift,flush=True)
