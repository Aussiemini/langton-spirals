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
from Lifetime29 import CORE,walk,check
O=CORE|{(-3,9),(9,-2),(-1,10),(-2,10)}
tr,F=check(O,'O3')
def prefix(s,u,i):
 v=Counter(p for p,d,c in u[:i])
 return set(s)^{z for z in v if v[z]%2},v
B,V=prefix(O,tr,1716)
dead={z for z in V if V[z]==F[z]}
A=B-dead
assert len(dead)==197 and tr[1716][:2]==((-4,-10),(0,-1))
C={(-10,-4),(-6,-6),(-5,-1),(-4,-2),(-3,-2),(-3,1)}
P=[C,C|{(-10,-7),(-10,-2),(-8,-7)},C|{(-12,-8),(-12,-1),(-10,-7),(-8,-7)}]
Q={(-14,1),(-14,0),(-13,0),(-13,1)}
def row(f,a):
 print(len(a),*(x+512+(y+512)*1024 for x,y in a),file=f)
with open('prefix.in','w') as f:
 for s in P+[C]:
  assert s<={p for p,h,c in walk(s,1500)}
  row(f,sorted(s))
 row(f,[p for p,h,c in tr[:1716]])
with open('ref635.txt','w') as f:
 for a in (dead,A,Q):row(f,sorted(a))
 row(f,[p for p,h,c in tr[1716:3716]])
for r,(end,parts) in enumerate([(1850,97),(2400,13),(2400,13)]):
 lines=open('r%d.log'%r).readlines()
 d=[list(map(int,l.split()[1:])) for l in lines if l.startswith('DONE ')]
 assert sorted(a[0] for a in d)==list(range(parts)) and all(a[1:3]==[r,end] for a in d)
 print('Summary',r,[sum(a[k] for a in d) for k in (3,4,5,6)],max(a[7] for a in d),max(a[8] for a in d),min(a[9] for a in d))
 H=[l.split(' ',6) for l in lines if l.startswith('H ')]
 for l in [max(H,key=lambda z:int(z[1])),max(H,key=lambda z:int(z[1])+int(z[2])),min(H,key=lambda z:int(z[3]))]:
  k,left,err,t,n=map(int,l[1:6])
  s=literal_eval(l[-1])
  u=list(walk(s,50000))
  assert u[:1500]==list(walk(P[r],1500)) and t<=end and len(s)<=12
  b,v=prefix(s,u,t)
  assert not dead-set(v) and len(set(s)&set(v))==n
  # The log shows only marks needed for the matching segment.
  # Complete the optional unused budget to minimize the discrepancy.
  s+=sorted(A-set(v)-set(s))[:12-len(s)]
  u=list(walk(s,50000))
  b,v=prefix(s,u,t)
  D=(B^b)-dead
  assert len(D)==err and u[t-left:t+k]==tr[1716-left:1716+k]
  assert u[t-left-1]!=tr[1716-left-1] and u[t+k]!=tr[1716+k]
  T=1+max(j for j in range(len(u)-104) if u[j][2]!=u[j+104][2])
  print(r,t,k,left,len(D),u[t+k],T,replay(s,T),s)

