"""Audit the logs of the one-square scans. Run with Python 3.10+ after Extensions."""
from itertools import combinations
from pathlib import Path
from collections import Counter

NINE = '-149,-130 -151,-141 -178,-119 -58,-177 98,-38 -49,110 -101,23 72,-23 91,6'.split()
if not __debug__:
    raise SystemExit("Please run without -O or -OO.")


def audit(name, label):
    src = Path(name+'.txt').read_text().splitlines()
    out = iter(Path(label+'.log').read_text().splitlines())
    parsed = {}
    counts = Counter()
    best = {}
    head = next(out, None)
    for original in src:
        assert head == 'base ' + original
        onset, *points = original.split()
        seed = frozenset(points)
        assert len(seed) == 7 and seed not in parsed
        assert all(max(map(abs, map(int, p.split(',')))) <= 200 for p in seed)
        row = {k:int(v) for k,v in (item.split('=') for item in next(out).split())}
        assert row['unresolved'] == 0
        assert row['replayed'] + row['never_read'] == row['placements'] == 401**2-7
        counts.update(row)
        head = next(out, None)
        assert head and head.startswith('best ')
        while head and head.startswith('best '):
            _, q, t, shift = head.split()
            assert q not in seed and max(map(abs, map(int, q.split(',')))) <= 200
            n = int(t.split('=')[1])
            assert n > int(onset)
            assert parsed.setdefault(seed, n) == n
            assert best.setdefault(seed | {q}, n) == n
            head = next(out, None)
    assert head is None
    top = max(best.values())
    winners = [sites for sites, n in best.items() if n == top]
    print(label, len(src), dict(counts), 'max', top, 'unique winners', len(winners))
    if name == 'subsets':
        assert set(parsed) == set(map(frozenset, combinations(NINE, 7)))
        assert top == 2374223 and winners == [frozenset(NINE[:8])]
        print('Distinct eight-square starts with at least seven of the nine:', 36*(401**2-9)+9)
    return parsed

if __name__ == '__main__':
    audit('subsets','subsets')
    pairs = audit('pairs','extension')
    assert list(pairs.values()) == [2342066, 2622403]
    extra = audit('other15','other15')
    assert len(extra)==15 and not set(pairs).intersection(extra)
    rows=Path('encore.txt').read_text().splitlines()
    assert len(rows)==53
    k=0
    for name in ['subsets','extension','other15']:
        lines=Path(name+'.log').read_text().splitlines()
        best_rows=[row for row in lines if row.startswith('best ')]
        assert len(lines)==3*len(best_rows)
        for b,c,m in zip(lines[0::3],lines[1::3],lines[2::3]):
            cnt,t,*squares=rows[k].split()
            assert 'replayed='+cnt+' ' in c and ' T='+t+' ' in m
            assert b.split()[2:]==squares[:-1] and m.split()[1]==squares[-1]
            k+=1
    assert k==53
    print('Both passes agree for all', k, 'bases.')
