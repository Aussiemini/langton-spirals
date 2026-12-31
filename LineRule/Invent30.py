"""A one-move check of the row and column invariants for Langton's ant.

Start at the origin facing north. Number headings N,E,S,W by h=0,1,2,3.
Let sigma(x,y)=(-1)**(x+y). The alternating black score of each row or
column is the sum of sigma over its black cells. For any integer r,c set

    R_r = h [y=r] + 2 [y>r]
    C_c = (1-h) [x=c] + 2 [x>c]

at pose (x,y,h). On every row, alternating score minus R_r is constant
modulo four. On every column, alternating score minus C_c is constant
modulo four. In particular two walks with the same starting and ending
poses have equal changes of alternating score modulo four in each line.

Proof. The heading parity equals (x+y) mod 2, since both change at every
move. One move changes the score on the current row and column by
(-1)**h times the turn (+1 right, -1 left) and no other scores. Checking
the four headings and two turns gives the very same potential changes.
Only lines through the departure or arrival need checking, since no other
line changes equality or side. The eight checks below thus cover all
moves, regardless of board size. The longer replays serve as test cases.
"""
from collections import Counter

if not __debug__:
    raise SystemExit("Run without -O")

DIR = ((0,1), (1,0), (0,-1), (-1,0))
START = (0,0,0)
CORE = {(-3,-2),(-4,-2),(-5,-1),(-3,1),(-9,-6),(-8,-7),(-7,-8),(-6,-7),(-6,-6)}
B = CORE | {(-3,9),(9,-2)}
COVERS = (
    B | {(-1,14),(-1,15)},
    CORE | {(4,1),(-4,8),(2,9),(-2,8)},
    B | {(2,14),(1,15)},
    B | {(1,14),(-3,14)},
    B | {(-1,10),(-2,10)},
)

def potential(p,axis,i):
    # axis 0 indexes columns by x, axis 1 indexes rows by y.
    h = p[2]
    return (h if axis else 1-h)*(p[axis]==i) + 2*(p[axis]>i)

def step(p,black):
    x,y,h = p
    d = (h + (3 if black else 1)) % 4
    dx,dy = DIR[d]
    return x+dx,y+dy,d

def local():
    for h in range(4):
        p = h%2,0,h
        for black in (False,True):
            q = step(p,black)
            increment = (-1)**(p[0]+p[1]+black)
            assert (q[0]+q[1]+q[2]) % 2 == 0
            for a in (0,1):
                for i in {p[a],q[a]}:
                    change = potential(q,a,i) - potential(p,a,i)
                    assert (change - increment*(i==p[a])) % 4 == 0
    print("All eight one-move cases passed")

def check(p,score,lo,hi):
    for a in (0,1):
        for i in range(lo,hi+1):
            assert (score[a,i] - potential(p,a,i) + potential(START,a,i)) % 4 == 0

def exhaustive(limit=16):
    # Choose a colour only on first read. Later reads are forced.
    board = {}
    score = Counter()
    counts = [0]*(limit+1)
    def visit(p,t,lo,hi):
        counts[t] += 1
        check(p,score,lo,hi)
        if t == limit:
            return
        z = x,y = p[:2]
        first = z not in board
        for black in ((board[z],) if z in board else (False,True)):
            board[z] = not black
            change = (-1)**(x+y+black)
            score[0,x] += change
            score[1,y] += change
            q = step(p,black)
            visit(q,t+1,min(lo,q[0],q[1]),max(hi,q[0],q[1]))
            score[0,x] -= change
            score[1,y] -= change
            board[z] = black
        # A square first seen in this frame is restored to unknown here.
        if first:
            del board[z]
    visit(START,0,0,0)
    print("Legal words by length 0 through",limit,counts)

def replay(seed,steps):
    b = set(seed)
    p = START
    for _ in range(steps):
        q = step(p,p[:2] in b)
        b.symmetric_difference_update({p[:2]})
        p = q
        # Recompute from the two black sets, independent of the DFS tally.
        score = Counter()
        for x,y in seed ^ b:
            change = (-1)**(x+y+((x,y) in seed))
            score[0,x] += change
            score[1,y] += change
        extent = max(max(abs(x),abs(y)) for x,y in seed | b | {p[:2]})
        check(p,score,-extent,extent)

if __name__ == "__main__":
    local()
    exhaustive()
    for name,seed in zip(("A","M","O1","O2","O3"),COVERS):
        replay(seed,1500)
        print(name,"passed every step through 1500")
