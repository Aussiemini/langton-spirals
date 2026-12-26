"""Verify Langton ant Busy Ant lower-bound witnesses. Python 3, standard library.

Usage: python Verify.py < starts.txt
Each nonblank non-comment line is "n: x,y x,y ..." with exactly n distinct
initial black sites. T is zero based. Increase --limit if a run is unresolved.
The default limit counts moves simulated, not the claimed highway onset.
"""
import argparse
import sys

DIRECTIONS = ((0, 1), (1, 0), (0, -1), (-1, 0))
PERIOD = 104
STRIDE = 1024


def certificate(black, x, y, d, word):
    """Return the shift if this block provably repeats for ever, else None."""
    # Reconstruct each read location by reversing the moves. Also recover
    # the parity of flips, so that the pre-block board is black XOR odd.
    u, v, h = x, y, d
    reads = set()
    odd = set()
    for left in reversed(word):
        dx, dy = DIRECTIONS[h]
        u -= dx
        v -= dy
        h = (h + (1 if left else -1)) % 4
        reads.add((u, v))
        odd.symmetric_difference_update(((u, v),))
    a, b = x - u, y - v
    if h != d or abs(a) != 2 or abs(b) != 2:
        return None

    # Let U be the union of all rays from reads with step (a,b).
    # Both boards are represented by finite sets on an unbounded lattice.
    # Compare the old board at q with the new board at q+(a,b) for q in U.
    # If equal, the next block follows the same turns one shift ahead.
    # The same equality propagates: the block flips translate by (a,b)
    # and U+(a,b) is contained in U. This proves indefinite repetition.
    # Two integer sites differ by a whole multiple of (a,b) iff they
    # have the same cross product and the same x parity, since |a|=2.
    first = {}
    for i, j in reads:
        key = (b*i - a*j, i % 2)
        first[key] = min(first.get(key, a*i), a*i)
    mismatch = black ^ odd ^ {(i-a, j-b) for i, j in black}
    for i, j in mismatch:
        threshold = first.get((b*i - a*j, i % 2))
        if threshold is not None and a*i >= threshold:
            return None
    # Every proper divisor of 104 divides 52 or 8. Testing the cyclic
    # word against both shifts excludes any smaller eventual turn period.
    if any(word == word[k:] + word[:k] for k in (8, 52)):
        return None
    return a, b


def verify(cells, limit=4_194_304):
    black = set(cells)
    turns = bytearray()
    x = y = d = 0
    for _ in range(limit // STRIDE):
        for _ in range(STRIDE):
            p = x, y
            if p in black:
                turns.append(1)
                black.remove(p)
                d = (d - 1) & 3
            else:
                turns.append(0)
                black.add(p)
                d = (d + 1) & 3
            dx, dy = DIRECTIONS[d]
            x += dx
            y += dy
        word = turns[-PERIOD:]
        if turns[-2*PERIOD:-PERIOD] != word:
            continue
        shift = certificate(black, x, y, d, word)
        if shift is not None:
            # Earliest index from which all turns agree with those 104
            # later. The preceding mismatch rules out an earlier onset.
            onset = len(turns) - PERIOD
            while onset and turns[onset-1] == turns[onset+PERIOD-1]:
                onset -= 1
            return onset, shift
    raise RuntimeError("unresolved within the simulation limit")


def parse(line):
    n, data = line.split(':', 1)
    cells = [tuple(map(int, pair.split(','))) for pair in data.split()]
    if len(cells) != int(n) or len(set(cells)) != len(cells) or any(len(p) != 2 for p in cells):
        raise ValueError("expected n distinct x,y pairs")
    return cells


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--limit', type=int, default=4_194_304,
                        help='move budget, rounded down to a multiple of 1024')
    args = parser.parse_args()
    failed = False
    for line_no, line in enumerate(sys.stdin, 1):
        line = line.partition('#')[0].strip()
        if not line:
            continue
        try:
            cells = parse(line)
            radius = max((max(abs(x), abs(y)) for x, y in cells), default=0)
            onset, (a, b) = verify(cells, args.limit)
            print(f"n={len(cells)} R={radius} T={onset} shift=({a},{b})", flush=True)
        except (ValueError, RuntimeError) as e:
            print(f"line {line_no}: {e}", file=sys.stderr, flush=True)
            failed = True
    return int(failed)


if __name__ == '__main__':
    sys.exit(main())
