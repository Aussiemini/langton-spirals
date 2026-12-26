"""Chain 13-return strips. Each strip takes an independent index."""
from Build import build, point, SEED
from core import simulate, highway, SE, sites, Rays, minus, neg, moving, check

def enter(b):
    for w in range(600,0,-2):
        b.add(point(-199,w-1))
    for u in range(-200,0,2):
        if u!=-200:b.add(point(u,0))
        b.discard(point(u+1,-1))
    return b

def tile():
    b=enter(build(4))
    for u in range(334,-200,-2):
        b.add(point(u,-400))
    for w in range(-400,-600,-2):
        b.add(point(-199,w-1))
    return b

O=point(-200,600)
def local(z):
    return minus(O,z)
def terminal():
    return enter({(-y,x) for x,y in SEED})
def board(k,q):
    return independent([q]*k)

def independent(indices):
    k=len(indices)
    start=set()
    for j in range(k+1):
        part=terminal() if j==k else tile()|{moving(16*indices[j])}
        for z in part:
            x,y=local(z)
            start.add((x+600*j,y+600*j))
    return start
def verify_tile():
    fixed={local(z) for z in tile()}
    check(all(0<=sum(z)<1200 for z in fixed),'fixed')
    V=(32,-32)
    h=local(moving(0))
    check(0<=sum(h)<1200 and sum(V)==0,'marker strip')
    check(not any(z in Rays({h},V) for z in fixed),'marker')
    legs=[(b+800,l) for b,l in sites]
    t=2017404
    states,reads,turns=simulate(fixed|{h},t,legs)
    check(all(0<=sum(z)<1200 for z in reads[:t]),'strip')

    check(states[t][1:]==((600,600),0),'exit')
    a={h,local(moving(16))}
    s,prev=V,0
    for b,l in legs:
        c,p,d=states[b]
        e,r,f=states[b+l]
        check(d==f and minus(r,p)==s,'leg')
        rays=Rays(a,s)
        check(not any(z in rays for z in reads[prev:b+l]),'collision')
        a=c^{minus(z,s) for z in e^a}
        s,prev=neg(s),b
    rays=Rays(a,s)
    check(not any(z in rays for z in reads[prev:t]),'final')
    check(sum(l for b,l in legs)==49452,'length')
    print('Verified tile')
def finish():
    b=board(0,0)
    st,p,t=simulate(b,800,[])
    i=800
    while i and t[i-1]==t[i+103]:i-=1
    st,p,t=simulate(b,i,[])
    check(all(sum(z)>=0 for z in b|set(p)),'terminal strip')
    word,u,_=highway(st,p,t,i)
    ref=highway(*simulate(set(),9977,[]),9977)[0]
    check(word in ref*2 and u==SE,'terminal')

    check(i==798,'terminal onset')
    print('Terminal onset',i)
if __name__=='__main__':
    finish()
    verify_tile()

