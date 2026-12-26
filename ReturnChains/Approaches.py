"""Check which periodic approaches can return from the end of the 13th track."""
from core import simulate, moving, sites, V, minus, neg, check
from Build import load
from collections import Counter

def uv(p):
    x,y=p
    return y-x,x+y

def anchor():
    stop=1640000
    states,reads,turns=simulate(load('f4.txt')|{moving(0)},stop,sites)
    a={moving(0),moving(16)}
    s=V
    for b,l in sites:
        a=states[b][0]^{minus(z,s) for z in states[b+l][0]^a}
        s=neg(s)
    check(s==V,'balance')
    board=set(map(uv,states[stop][0]))
    changed=set(map(uv,a))
    diff=changed^board^{(u+64,w) for u,w in board}
    check(max(u for u,w in diff)==359,'seam')
    check(min(u for u,w in changed)==1158,'moving mask')
    check(uv(states[stop][1])==(280,172),'cut')
    print('Seam and moving mask verified')
    templates=[]
    for j,l in [(0,104),(16,116),(17,984),(25,7356)]:
        b=sites[j][0]
        templates.append(template(reads,b,l))
    return board,templates

def template(reads,b,l):
    u,w=uv(reads[b])
    shift,z=uv(reads[b+l])
    check(minus(reads[b],reads[b-1])==minus(reads[b+l],reads[b+l-1]),'heading')
    check(z==w and shift!=u,'axis')
    d=1 if shift>u else -1
    return [(d*(a-u),d*(c-w)) for a,c in map(uv,reads[b-1:b+l+1])]

def extra():
    _,reads,_=simulate(load('base.txt')|{(-420,414)},640000,[])
    return template(reads,638224,1312)

def prepare(t):
    du=t[-1][0]
    check(64%du==0 and du>0,'spacing')
    needs={}
    for u,w in t[1:-1]:
        key=(u%du,w)
        needs[key]=max(u,needs.get(key,u))
    odds={p for p,n in Counter(t[1:-1]).items() if n%2}
    # Find colour at the first read on each class, taken over all periods.
    bits={}
    for p,b,c in zip(t,t[1:],t[2:]):
        u,w=b
        key=(u%du,w)
        x,y=u-p[0],w-p[1]
        dx,dy=c[0]-u,c[1]-w
        check(abs(x)==abs(y)==1 and x*dx+y*dy==0,'turn')
        if needs[key]==u and key not in bits:
            bits[key]=x*dy-y*dx<0
    check(len(bits)==len(needs),'coverage')
    check((not any(bits.values()))==(len(t)==106),'blank requirement')
    check(max(u for u,w in t)<300,'template span')
    return du,bits,odds

def choices(b,t):
    du,bits,odds=prepare(t)
    low=min(w for u,w in b)
    high=max(w for u,w in b)
    tail={(u%64,w) for u,w in b if 384<=u<448}
    req=sorted(bits,key=lambda k:-bits[k])
    horizontal=t[0][0]==t[0][1]
    for a in range(low-max(w for r,w in bits),high-min(w for r,w in bits)+1):
        if (a%2==0)!=horizontal: continue
        for m in range(a%2,du,2):
            if all((((r+m+j)%64,w+a) in tail)==bits[r,w]
                   for r,w in req for j in range(0,64,du)):
                yield a,m
def response(b,t,a,m,standard):
    du,bits,odds=prepare(t)
    floor=-512
    C={(u,w) for u,w in b if u>=384}
    for u,w in b:
        if 384<=u<448:
            C.update((j,w) for j in range(u-64,floor-1,-64))
    for u,w in odds:
        C.symmetric_difference_update((j,w+a) for j in range(m+u-du,floor-1,-du))
    x,y=m,a
    dx,dy=-t[0][0],-t[0][1]
    path=[]
    turns=bytearray()
    for i in range(2000000):
        check(x>=floor+8,'guard')
        p=x,y
        path.append(p)
        black=p in C
        turns.append(black)
        C^={p}
        dx,dy=(dy,-dx) if black else (-dy,dx)
        x+=dx
        y+=dy
        if i<1024 and i<len(t)-2:
            check((x,y)==(m+t[i+2][0],a+t[i+2][1]),'phase')
        if (x<1600 and abs(y)<300) or (i+1)%1024 or turns[-104:]!=turns[-208:-104]:continue
        block=path[-104:]
        r,s=x-block[0][0],y-block[0][1]
        if r<0 or abs(r)+abs(s)!=4 or r*s:continue
        if (104-2*sum(turns[-104:]))%4:continue
        odd={p for p,n in Counter(block).items() if n%2}
        delta=(C^odd)^{(u-r,w-s) for u,w in C}
        lo={}
        for u,w in block:
            k=u*s-w*r,(u if r else w)%4
            lo[k]=min(lo.get(k,10**12),u*r+w*s)
        if not any(u*r+w*s>=lo.get((u*s-w*r,(u if r else w)%4),10**12) for u,w in delta):
            check(turns[-104:] in standard*2,'unexpected exit cycle')
            check(min(z[0] for z in path)>=-3,'near disturbance')
            return r,s
    raise ValueError('unresolved')
if __name__=='__main__':
    b,ts=anchor()
    standard=simulate(set(),9977,[])[2][-104:]
    counts=Counter()
    for t,n in zip(ts+[extra()],[20,3,0,0,0]):
        opts=list(choices(b,t))
        check(len(opts)==n,'option count')
        print('period',len(t)-2,'options',len(opts),flush=True)
        for a,m in opts:
            exit_shift=response(b,t,a,m,standard)
            print('  lane',a,'phase',m,'exit',exit_shift,flush=True)
            counts[exit_shift]+=1
    print(counts)
