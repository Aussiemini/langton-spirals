from Rule import *
from contextlib import redirect_stdout
import io
groups=[{(-4,-10),(-3,-10),(-3,-9)},{(2,7),(0,6),(1,7),(0,5),(1,6)},{(0,1),(-1,1)},{(-4,-6),(-5,-6)}]
def coords(w):
    return {z for z,h,c in w}
def word(w):
    return ''.join('L' if c else 'R' for z,h,c in w)
def state(g,w):
    return g ^ {z for z,n in Counter(z for z,h,c in w).items() if n%2}
def certify(xg,pose,l,n,m,ref,seed,f,j,gap):
    assert X in xg and Y not in xg
    r=l+8+n+29+m
    x,b,end=play(xg,pose,r+gap)
    assert not coords(x[:l])&D0
    assert x[l][:2]==P1 and word(x[l:l+8])==A8
    t=l+8+n
    assert not coords(x[l+8:t])&D1
    assert x[t][:2]==P2 and word(x[t:t+29])==A29
    board=state(xg,x[:t])
    assert all((p in board)==e2[p] for p in e2.keys()-D1)
    assert not coords(x[t+29:r])&D2
    assert (x[r][:2] if gap else end)==P3
    board=state(xg,x[:r])
    assert all((p in board)==e3[p] for p in e3.keys()-D2)
    assert not coords(x[r:])&D3
    assert end==ref[j][:2]
    v=Counter(p for p,h,c in ref[:j])
    future_dead={z for z in v if v[z]==f[z]}
    assert (b^state(seed,ref[:j]))|D3 <=future_dead
    assert future_dead<=coords(x)
    # Build the predicted prefix from X alone and the two inserted words.
    def block(pose,w):
        end,req,odd=compile_word(pose,w)
        return play({z for z,c in req.items() if c},pose,len(w))[0]
    pred=x[:l]+x[l+8:t]+block(P2,B61)+x[t+29:r]+block(P3,B4)+x[r:]
    assert future_dead<=coords(pred)
    # Only here simulate Y to cross-check the rule.
    y,other,finish=play(xg^D0,pose,r+gap+28)
    assert y==pred and finish==end and other^b==D3
    return t,r

for name,base,seed,l,n,m,j,gap,masks in [
 ('B',B,M,1813,961,919,3722,28,[0,1,4,5,8,9,12,13]),
 ('H',H,H|{X},1821,1025,887,3770,0,[0,1,2,3,8,9,10,11])]:
    with redirect_stdout(io.StringIO()):
        ref,f=check(seed,name)
    for mask in masks:
        xg=base.union({X},*(g for i,g in enumerate(groups) if (mask>>i)&1))
        pose=((-2,-1),(-1,0)) if mask&4 else ((0,0),north)
        start=l-7*bool(mask&4)-12*(mask&10).bit_count()
        t,r=certify(xg,pose,start,n,m,ref,seed,f,j,gap)
        print('checked',name,mask,len(xg),start,t,r,r+28)
