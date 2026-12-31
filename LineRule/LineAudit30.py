"""Independent checks of the projections, corner split, and saved witnesses.
For the full enumeration rerun the Java searches. Use Python with assertions.
"""
from pathlib import Path
from itertools import product
import re
from SplitCovers29 import CORE,seeds,walk
from Detour30Audit import slow_check
from functools import cache
if not __debug__:raise SystemExit('Enable assertions')
core=[(-3,-2),(-4,-2),(-5,-1),(-3,1),(-9,-6),(-8,-7),(-7,-8),(-6,-7),(-6,-6)]
assert set(core)==CORE
def sign(z):return 1-2*(sum(z)%2)
def score(s,d,free):
    a={}
    for z in s:
        k=z[d]
        if k not in free:a[k]=(a.get(k,0)+sign(z))%4
    return {k:v for k,v in a.items() if v}
@cache
def axes(i,t):
    tr=[z for z,_,_ in walk(seeds[i],100000)]
    free=set(tr[:t])-set(tr[t:])
    x,y=map(set,zip(*free))
    return len(free),x,y
def reach(i,t,o):
    n,x,y=axes(i,t)
    f=seeds[i]-CORE
    if o!=9:f=f|{core[o]}
    return score(f,0,x),score(f,1,y)
def verify(log,expected):
    lines=Path(log).read_text().splitlines()
    assert not any('OPEN' in l for l in lines)
    results=[]
    for l in lines:
        if l.startswith('id='):
            i,t,k=map(int,re.findall(r'-?\d+',l)[:3])
            m,x,y=axes(i,t)
            assert k==m
            rows={}
        if l.startswith('omit='):
            o,n8,n9,n10,n11,n12,op=map(int,re.findall(r'\d+',l.replace('counts8to12','counts')))
            assert op==0 and o not in rows
            rows[o]=n12
            a,b=reach(i,t,o)
            if i==4:
                assert a=={9:3} and b=={9:1}
                assert all(-15<=v<=15 for v in x|y)
            else:
                assert sum(min(r,4-r)for r in b.values()) >= (2 if o==9 else 3)
        if l.startswith('done '):
            j,u,leaves,op,mx,mt=map(int,re.findall(r'\d+',l)[:6])
            assert (j,u)==(i,t) and not op and leaves==sum(rows.values())
            g={tuple(map(int,z)) for z in re.findall(r'\((-?\d+),(-?\d+)\)',l)}
            assert len(g)==12 and len(CORE-g)<=1
            o=core.index(next(iter(CORE-g))) if CORE-g else 9
            assert o in rows
            assert reach(i,t,o)==(score(g-CORE,0,x),score(g-CORE,1,y))
            slow_check(g,mt)
            print('verified',i,t,sorted(rows),leaves,mt,flush=True)
            results.append((i,t,sorted(rows)))
    assert results==expected
def corner():
    # Four points, only two on the far row and column. Check all possible
    # parity/equality classes for the near coordinates, including coincidences.
    for X,Y in product([16,17],repeat=2):
        for a,b,c,d in product([8,9,7,6,5],repeat=4):
            g={(X,Y),(a,Y),(X,b),(c,d)}
            if len(g)<4:continue
            if score(g,0,{5,6,7,8})!={9:3} or score(g,1,{5,6,7,8})!={9:1}:continue
            assert Y%2==0 and ((X%2==0 and a==9 and b%2==1 and b!=9 and d==9 and c%2==1 and c!=9) or
                               (X%2==1 and b==9 and a%2==0 and c==9 and d%2==0))
    assert Path('cornerRays30.log').read_text().splitlines()[-1]=='periods=80 bases=270 finite=115153 trials=1727295 open=0 ray depth counts=[1483, 0, 2, 0, 0]'
    print('corner split verified')
if __name__=='__main__':
    corner()
    verify('lineSearch30.log',[(i,2990 if i!=1 else 1308,list(range(10)))for i in (0,2,3,1)])
    verify('keepNine30.log',[(i,3997,[9])for i in (0,2,3)])
    verify('fastCross30_0.log',[(4,2990,[0])])
    verify('testFastCross30.log',[(4,2990,[9])])
    verify('fastCross30_1365.log',[(4,1365,list(range(1,9)))])
    print('all saved line-search witnesses passed')

