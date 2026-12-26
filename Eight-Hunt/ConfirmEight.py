"""Independent direct replay and finite ray certificate for one eight-cell start."""
if not __debug__:
    raise SystemExit("Please run without -O or -OO.")
seed = [(-149, -130), (-151, -141), (-178, -119), (-59, -158), (-118, -198), (-37, 24), (-25, 43), (-12, 79)]
assert len(set(seed)) == 8 and all(max(abs(x), abs(y)) <= 200 for x,y in seed)
black = set(seed)
first = {}
required = set(seed)
word = bytearray()
x, y, dx, dy = 0, 0, 0, 1

def move():
    global x,y,dx,dy
    p = (x,y)
    if p in required and p not in first:
        first[p] = len(word)
    word.append(p in black)
    if p in black:
        black.remove(p)
        dx, dy = -dy, dx
    else:
        black.add(p)
        dx, dy = dy, -dx
    x += dx
    y += dy

for _ in range(4_000_000):
    move()
base = black.copy()
pose = x,y,dx,dy
reads = set()
for _ in range(104):
    reads.add((x,y))
    move()
u,v = x-pose[0], y-pose[1]
assert (dx,dy)==pose[2:] and abs(u)==abs(v)==2
# Before the block and after it, compare every potential future read
# with its translate. After the x projection passes every black cell
# on both boards, all further comparisons are white against white.
edge = max(u*a for a,b in base | black)
for a,b in reads:
    while u*a <= edge:
        assert ((a,b) in base) == ((a+u,b+v) in black)
        a,b = a+u,b+v
# The equality on all forward translates forces another copy of the
# block and propagates to every later copy, since flips correspond.
cycle = word[-104:]
primitive = next(k for k in range(1,105) if cycle == cycle[k:]+cycle[:k])
assert primitive==104
start = len(word)-104
while start and word[start-1]==word[start+103]:
    start -= 1
assert start == 2_622_403 and (u,v) == (2,2)
assert first[seed[-1]] == 1_812_331
print('T',start,'shift',(u,v),'primitive',primitive)
print('first reads', [(p,first[p]) for p in seed])
