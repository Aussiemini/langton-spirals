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
from itertools import combinations
C={(-10,-4),(-6,-6),(-5,-1),(-4,-2),(-3,-2),(-3,1)}
E=[(-15,-8),(-15,-7),(-15,-3),(-14,-4),(-14,-3),(-14,-2),(-13,-4),(-13,-3),(-12,-9),(-12,-8),(-12,-1),(-10,-7),(-10,-2),(-9,-10),(-8,-7)]
assert len(set(E))==15 and not C.intersection(E)
L=sorted(combinations(range(15),4),key=lambda c:sum(1<<i for i in c))
def passes(p,q):
 for axis,line,lo,hi,score in [(1,15,-19,18,1),(1,9,-15,10,-1),(1,9,-15,10,1),(1,14,14,14,2),(0,9,-19,10,-1)]:
  if all(lo<=z[axis]<=hi for z in [p,q]) and (sum((-1)**sum(z) for z in [p,q] if z[axis]==line)-score)%4==0:return True
 return False
rows={}
for line in open('gates.log'):
 assert line.startswith('DONE '),line
 _,slot,a,b,c,far,t,s=line.split(' ',7)
 slot,a,b,c,far,t=map(int,[slot,a,b,c,far,t]);S=literal_eval(s)
 assert len(set(S))==len(S) and 10<=len(S)<=12 and slot not in rows
 assert set(S[:6])==C and a==len(L[slot::60])
 assert tuple(E.index(z) for z in S[6:10]) in L[slot::60]
 if len(S)==12:assert passes(*S[-2:])
 v=replay(S,t)
 rows[slot]=a,b,c,far,t,S,v
assert set(rows)==set(range(60))
print('counts',*[sum(r[i] for r in rows.values()) for i in range(3)])
print('furthest coordinate',max(r[3] for r in rows.values()))
print('latest sampled onset',max(r[4:] for r in rows.values()))
first={int(j):int(n) for j,n in map(str.split,open('first.log'))}
assert first=={j:r[1] for j,r in rows.items()}
print('Independent first-contact counts agree for all 60 slots.')
