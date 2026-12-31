from ast import literal_eval
from math import comb
from collections import Counter
import re
if not __debug__:raise RuntimeError('assertions required')
def replay(S,t):
 b={complex(*p) for p in S};p=0j;d=1j
 for _ in range(t-1):
  d*=1j if p in b else -1j
  b.symmetric_difference_update([p]);p+=d
 prev=p in b;d*=1j if prev else -1j;b.symmetric_difference_update([p]);p+=d
 start=b.copy();p0=p;d0=d;path=[];word=[]
 for _ in range(104):
  path.append(p);word.append(p in b);d*=1j if p in b else -1j
  b.symmetric_difference_update([p]);p+=d
 v=p-p0
 assert d==d0 and abs(v.real)==abs(v.imag)==2 and prev!=word[-1]
 assert all(word!=word[k:]+word[:k] for k in range(1,104))
 diff=start^{z-v for z in b}
 for z in set(path):
  for a in diff:
   u=(a-z)/v
   assert u.imag!=0 or u.real<0 or not u.real.is_integer()
 return v
P=[]
for line in open('pop.in'):
 a=list(map(int,line.split()));S=set(zip(a[::2],a[1::2]));assert len(a)==24 and len(S)==12;P.append(S)
assert len(P)==30 and len(set(map(frozenset,P)))==30
f=Counter(z for S in P for z in S)
C={p for p in f if f[p]==30};R={p for p in f if f[p]==1};M=set(f)-C-R
K=(-17,-1)
assert (len(C),len(M),len(R))==(8,14,46) and K in M
key=lambda z:(z[1],z[0])
def mask(S,L):return sum(1<<i for i,z in enumerate(sorted(L,key=key)) if z in S)
total=0;best=0
for fn in ['census','census7','fill','six']:
 if fn=='census':expect={i:sum(comb(59-h,3) for h in range(i,60,6)) for i in range(6)}
 if fn=='census7':expect={i:8*sum(comb(k,2)*len(range(k+1+i,59,6)) for k in range(2,59)) for i in range(6)}
 if fn=='fill':expect={i:comb(13,5)+46*comb(13,4) for i in range(256) if i.bit_count()==7}
 if fn=='six':expect={i:comb(14,6)+46*comb(14,5) for i in range(256) if i.bit_count()==6}
 count=sum(expect.values());mx=0;dirs=[0]*4
 for line in open(fn+'.log'):
  if line.startswith('STEP '):continue
  a=re.fullmatch(r'DONE (\d+) (\d+) 0 (\[.*?\]) (\d+) (\[.*\])',line.strip());assert a,line
  i,n,H,t,W=map(literal_eval,a.groups());S=set(W)
  assert expect.pop(i)==n==sum(H) and len(H)==4 and min(H)>=0
  assert len(S)==12 and S<=set(f)
  dirs=[x+y for x,y in zip(dirs,H)]
  if fn=='census':assert C<=S and min(sorted(M|R,key=key).index(z) for z in S-C)%6==i
  if fn=='census7':
   inds=sorted(sorted((M|R)-{K},key=key).index(z) for z in S-C-{K})
   assert len(S&C)==7 and K in S and (inds[-1]-inds[-2]-1)%6==i
  if fn in ('fill','six'):assert mask(S,C)==i and len(S&R)<=1 and (fn=='six' or K not in S)
  v=replay(S,t);assert H[2*(v.real>0)+(v.imag>0)]>0
  if t>mx:mx=t;witness=W;shift=v
 assert not expect
 print(fn,count,dirs,mx,shift,witness)
 total+=count;best=max(best,mx)
print('total',total,'latest',best)
