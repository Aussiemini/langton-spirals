"""After a replay, verify the counts by inclusion-exclusion, replay each row's
slowest witness, and use the visit-list proof on the exceptional board.
The Java run is still needed for the other certificates."""
from math import comb
from pathlib import Path
import re
from itertools import combinations
from SplitCovers29 import CORE,seeds,E,walk,check
if not __debug__:raise SystemExit('Use assertions.')
D={(-4,-10),(-3,-10),(-3,-9),(2,7),(0,6),(1,7),(0,5),(1,6),(0,1),(-1,1),(-4,-6),(-5,-6)}
U=set.union(*seeds)
assert len(D)==12 and not D&U and len(U)==23 and len(CORE)==9
pools=[s|D for s in seeds]
def family(c):
    return comb(9,c)*sum((-1)**(len(group)+1)*comb(len(set.intersection(*group))-9,12-c)
        for k in range(1,6) for group in combinations(pools,k))
def slow_check(board,t):
    path=list(walk(board,t+105))
    turns=[b for p,h,b in path]
    assert turns[t-1]!=turns[t+103]
    (a,b),h,_=path[t]
    (x,y),d,_=path[t+104]
    v,w=x-a,y-b
    assert h==d and abs(v)==abs(w)==2
    B=set(board)
    for p,_,_ in path[:t]: B^={p}
    E=B.copy()
    for p,_,_ in path[t:t+104]: E^={p}
    delta=B^{(i-v,j-w) for i,j in E}
    # Compare board at the onset and pulled-back board one period later
    # along the whole infinite strip by algebraic incidence.
    assert not any((i-x)*v==(j-y)*w and (i-x)*v>=0 and (i-x)%2==0
                   for (x,y),_,_ in path[t:t+104] for i,j in delta)
def inspect(log,cs,condition,count):
    lines=Path(log).read_text().splitlines()
    total=0;opens=[]
    for line in lines:
        if line.startswith('completed '):continue
        cells={tuple(map(int,z)) for z in re.findall(r'\((-?\d+),(-?\d+)\)',line)}
        assert len(cells)==12 and cells<=U|D
        c=len(cells&CORE);assert condition(c,cells)
        if line.startswith('OPEN '):
            assert cells==E
            opens.append(c)
            continue
        row=line.split()
        assert int(row[0].split('=')[1])==cs.pop(0)==c
        n=int(row[1].split('=')[1])
        assert n==count(c) and int(row[2].split('=')[1])==opens.count(c)
        total+=n
        t=int(row[4].split('=')[1])
        slow_check(cells,t)
        print(log,c,n,t)
    assert not cs and lines[-1].endswith(f" {total} unresolved {len(opens)}")
    return total,len(opens)
if __name__=='__main__':
    rows=[inspect('Detour30High.log',[9,8,7],lambda c,s: c>=7,lambda c: comb(9,c)*comb(26,12-c)),
          inspect('Detour30Family.log',list(range(6,-1,-1)),lambda c,s:c<=6 and any(s<=p for p in pools),family)]
    rows.append(inspect('Detour30Base.log',list(range(6,-1,-1)),lambda c,s:c<=6 and s<=U,lambda c:comb(9,c)*comb(14,12-c)))
    D3={(-4,-10),(-3,-10),(-3,-9)}
    rows.append(inspect('Detour30Three.log',list(range(6,-1,-1)),
             lambda c,s:c<=6 and s<=U|D3 and s-U and all(s-p for p in pools),
             lambda c:comb(9,c)*(comb(17,12-c)-comb(14,12-c)-(5*comb(7,12-c)))))
    P=({(0,1),(-1,1)},{(-4,-6),(-5,-6)})
    rows.append(inspect('Detour30Pairs.log',list(range(6,-1,-1)),
             lambda c,s:c<=6 and any(s<=U|pair for pair in P) and s-U and all(s-p for p in pools),
             lambda c:2*comb(9,c)*(comb(16,12-c)-comb(14,12-c)-5*comb(6,12-c))))
    D5={(2,7),(0,6),(1,7),(0,5),(1,6)}
    rows.append(inspect('Detour30Five.log',[6],
             lambda c,s:c==6 and s<=U|D5 and s-U and all(s-p for p in pools),
             lambda c:comb(9,c)*(comb(19,6)-comb(14,6)-5*comb(9,6)+3*comb(7,6))))
    n,k=map(sum,zip(*rows))
    assert k==1 and n==42475848
    print('Distinct',n,'highways',n-k,'exception',k)
    check(E,"E")
