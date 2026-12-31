"""Run with Python 3 and assertions enabled. Times count moves before a read."""
from collections import Counter
from Lifetime29 import CORE, M, check, walk

X, Y = (9,-2), (7,-6)
O = CORE | {(-3,9), X, (-1,10), (-2,10)}
D = {(5,-6),(5,-5),(6,-7),(6,-5),(6,-4),(6,-2),
     (7,-7),(7,-4),(7,-3),(8,-4),(8,-3),(9,-4)}
def prefix(g,w,t):
    visits = Counter(z for z,h,c in w[:t])
    return g ^ {z for z,n in visits.items() if n%2}, visits

def join(ref,tr,freq,j,g,w,t):
    assert len(g)==13 and tr[j]==w[t]
    b,v = prefix(ref,tr,j)
    a,u = prefix(g,w,t)
    assert all(freq[z]==v[z] for z in a^b)
    assert all(freq[z]-v[z]+u[z]>0 for z in v)
    print('join',t,j,'differences',len(a^b))

def pair(ref,name,l,n,m,j,end):
    tr,freq = check(ref,name)
    base = ref - {(4,1),X}
    gx,gy = base|{X},base|{Y}
    x,y = [list(walk(g,5000)) for g in (gx,gy)]
    r = l+8+n+29+m
    assert x[:l]==y[:l] and x[l]!=y[l]
    assert x[l+8:l+8+n]==y[l:l+n]
    assert x[l+8+n+29:r]==y[l+n+61:r+24]
    assert x[r:end+1]==y[r+28:end+29]
    assert x[r]==((9,-3),(0,1),False)
    assert prefix(gx,x,r)[0]^prefix(gy,y,r+28)[0]==D
    assert all(z not in D for z,h,c in x[r:end])
    assert all(Counter(z for z,h,c in tr[:j])[q]==freq[q] for q in D)
    join(ref,tr,freq,j,gx,x,end)
    join(ref,tr,freq,j,gy,y,end+28)
    blocks = x[l:l+8],x[l+8+n:l+8+n+29],y[l+n:l+n+61],y[r+24:r+28]
    assert all(c for z,h,c in blocks[-1])
    print(name,l,r,r+28,[''.join('L' if c else 'R' for z,h,c in block) for block in blocks])
    return blocks

a = pair(M,'M',1813,961,919,3722,3758)
b = pair(O,'O3',1821,1025,887,3770,3770)
assert a==b
print('All four exceptional blocks agree, including positions, headings and colours.')
