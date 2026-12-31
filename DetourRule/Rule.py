"""Finite certificates for replacing a segment of a Langton walk.
Black is True. Positions and headings are pairs. Read at time zero.
"""
from itertools import product
from collections import Counter
from Lifetime29 import CORE, M, check, turn, add
if not __debug__:
    raise SystemExit("Enable assertions")
X,Y=(9,-2),(7,-6)
B=M-{(4,1)}
H=CORE|{(-3,9),(-1,10),(-2,10)}
Z=(9,-3)
east,north,south=(1,0),(0,1),(0,-1)
A8='RRRLLLLR'
A29='LLRRRRLRLLLLRLRRRRLLLLRLRRRRL'
B61='RRLLLLRRLLRRRRLLRRLRRLRLLRRRRLLRLLRRRRLLRRRRLLRLRRRRLRLLLLRRR'
B4='LLLL'
assert list(map(len,(A8,A29,B61,B4)))==[8,29,61,4]

def compile_word(pose,word):
    p,h=pose
    required,odd={},set()
    for c in word:
        assert c in 'LR'
        first=(c=='L')^(p in odd)
        if required.setdefault(p,first)!=first:
            raise ValueError("inconsistent reads")
        odd^={p}
        h=turn(h,c=='L')
        p=add(p,h)
    return (p,h),required,odd

def replace(pose,old,new,d):
    end,a,u=compile_word(pose,old)
    other,b,v=compile_word(pose,new)
    if end!=other:
        raise ValueError("different exits")
    extra={}
    for p,col in b.items():
        want=col^(p in d)
        if p in a:
            if a[p]!=want:
                raise ValueError("incompatible shared site")
        else:
            extra[p]=want
    return extra,d^u^v

def play(g,pose,n):
    b=g.copy()
    p,h=pose
    w=[]
    for _ in range(n):
        c=p in b
        w.append((p,h,c))
        b^={p}
        h=turn(h,c)
        p=add(p,h)
    return w,b,(p,h)

def audit(pose,old,new,d):
    extra,out=replace(pose,old,new,d)
    end,a,u=compile_word(pose,old)
    ok=0
    for bits in product([False,True],repeat=len(extra)):
        chosen=dict(zip(extra,bits))
        g={p for p,c in (a|chosen).items() if c}
        w,b,pose2=play(g^d,pose,len(new))
        equal=''.join('L' if c else 'R' for p,h,c in w)==new
        assert equal==(chosen==extra)
        if equal:
            assert pose2==end and (g^u)^b==out
            ok+=1
    assert ok==1
    print('lengths',len(old),len(new),'extra',len(extra),'assignments',2**len(extra),'pass',ok)
    return extra,out

D0={X,Y}
P1=(Y,east)
P2=((7,-7),south)
P3=(Z,north)
e1,D1=audit(P1,A8,'',D0)
e2,D2=audit(P2,A29,B61,D1)
e3,D3=audit(P3,'',B4,D2)
assert not e1 and D1=={(5,-7),(5,-6),(7,-7),X}
assert D2=={(5,-6),(5,-5),(6,-7),(6,-5),(6,-4),(6,-2),(7,-7),(7,-4),(7,-3),Z}
assert D3==(D2-{Z})|{(8,-4),(8,-3),(9,-4)}
assert e2.keys()&D1=={(5,-7),(5,-6),X}
assert e3.keys()&D2=={Z}
for pose,old,extra,forced in [(P1,A8,e2,D1),(P2,A29,e3,D2)]:
    _,req,odd=compile_word(pose,old)
    for z in extra.keys()&forced:
        before=req[z] if z in req else z==X
        assert (before^(z in odd))==extra[z]
    print('remaining white',sorted(z for z in extra.keys()-forced if not extra[z]))
    print('remaining black',sorted(z for z in extra.keys()-forced if extra[z]))

def square(x,y):
    return {(x+i,y+j) for i in (0,1) for j in (0,1)}
e4,D4=audit(((0,0),south),'RRRLLLLRLLLL','LLLLRLLLLRRR',square(-1,-1))
assert e4=={(-1,-1):False,(0,-1):False} and D4==square(-1,1)
print('12-step input',e4,'output',sorted(D4))
for pose,old,new,d in [(P1,'R','L',set()),(P2,A29,B61,set())]:
    try:
        replace(pose,old,new,d)
    except ValueError as exc:
        print('rejected',exc)
    else:
        raise AssertionError("bad pair accepted")
