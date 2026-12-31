"""Direct tests of the two exceptional rays, without insertion logic."""
from SplitCovers29 import CORE,walk
from Detour30Audit import slow_check
if not __debug__:raise SystemExit("Enable assertions.")
for y,t in [(8,115932),(14,126976)]:
    for n in [0,1,17,100]:
        X,Y=-191-2*n,-170-2*n
        start=(CORE-{(-9,-6)}) | {(9,y),(X,Y)}
        T=t+312*n
        slow_check(start,T)
        tr=list(walk(start,T+105))
        first=next(i for i,(z,h,c) in enumerate(tr) if z==(X,Y))
        # After reading the corner, rule out BOTH arms on the full tail.
        arms={(X,9)}|{(x,Y) for x in range(-14,15,2)}
        assert not any(z in arms for z,h,c in tr[first:])
        a,b=tr[T][0];c,d=tr[T+104][0];vx,vy=c-a,d-b
        for (i,j),_,_ in tr[T:T+104]:
            for u,v in arms:
                assert (u-i)*vy!=(v-j)*vx or (u-i)*vx<0 or (u-i)%2
        print('fourth y',y,'n',n,'first corner',first,'onset',T,'both arms avoided')
