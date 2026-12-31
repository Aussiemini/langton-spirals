"""Two closed walks testing the sharpness of the mod 4 row and column rule.

Read colours 0 and 1 stand for white and black. Coordinates increase east
and north. A pose at step t is recorded before the turn and flip.
"""
from collections import Counter

DIR = ((0,1),(1,0),(0,-1),(-1,0))
HEAD = "NESW"
DARK = {(-1,-3),(-1,-2),(0,-3),(0,-1),(1,-2),(1,-1)}

def run(start, word, show=False):
    black = set(start)
    x = y = heading = 0
    visited = set()
    for t, symbol in enumerate(word):
        z = x, y
        assert z not in visited
        visited.add(z)
        c = int(z in black)
        assert c == int(symbol)
        if show:
            print(f"{t:2}  {x:2} {y:2}  {HEAD[heading]}  {c}")
        black ^= {z}
        heading = (heading + 1 - 2*c) % 4
        dx, dy = DIR[heading]
        x, y = x+dx, y+dy
    assert (x,y,heading) == (0,0,0)
    rows, cols = Counter(), Counter()
    for i,j in start ^ black:
        delta = int((i,j) in black) - int((i,j) in start)
        signed = delta * (1 - 2*((i+j) % 2))
        rows[j] += signed
        cols[i] += signed
    def nz(c):
        return {k:v for k,v in c.items() if v}
    if show:
        print("End", x, y, HEAD[heading])
        print("Nonzero signed changes by row", nz(rows))
        print("Nonzero signed changes by column", nz(cols))
    return nz(rows), nz(cols)

if __name__ == "__main__":
    if not __debug__:
        raise SystemExit("Run Python with assertions enabled.")
    assert run(set(), "0000") == ({}, {})
    print(" t   x  y  h  colour")
    assert run(DARK, "0010010100100101", True) == ({-2:4}, {0:4})
