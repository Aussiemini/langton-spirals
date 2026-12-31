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
# Derive the first tier independently. Outside the last simulated block,
# intersect each ray analytically with both strips.
def hits(x,d):
 if d<0:x,d=-x,-d;lo,hi=-18,19
 else:lo,hi=-19,18
 return range(max(1,-((x-lo)//d)),(hi-x)//d+1)
def trace(S):
 b={complex(*z) for z in S}
 p=0j;d=1j;path=[];turn=[]
 for i in range(600000):
  path.append(p)
  c=p in b;turn.append(c)
  b.symmetric_difference_update([p]);d*=1j if c else -1j;p+=d
  if i%521!=520 or turn[-104:]!=turn[-208:-104]:continue
  v=p-path[-104]
  if abs(v.real)!=2 or abs(v.imag)!=2 or p-path[-1]!=path[-104]-path[-105]:continue
  # Bound all future translates by a scalar projection. This suffices
  # once all the old history is strictly behind the repeated band.
  block=path[-104:]
  old=b.copy()
  for z in block:old.symmetric_difference_update([z])
  diff=old^{z-v for z in b}
  if max(((z/v).real for z in diff),default=-1e9)>=min((z/v).real for z in block):
   continue
  sites={z for z in path if -19<=z.real<=10 or -19<=z.imag<=18}
  for z in block:
   for j in hits(int(z.imag),int(v.imag)):sites.add(z+j*v)
   for j in hits(int(z.real),int(v.real)):
    if -19<=(z+j*v).real<=10:sites.add(z+j*v)
  return len(sites-{complex(*p) for p in S})
 raise AssertionError(S)
def worker(j):
 return sum(trace(C|{E[k] for k in I}) for I in L[j::60])
if __name__=='__main__':
 from concurrent.futures import ProcessPoolExecutor
 with ProcessPoolExecutor(3) as ex:
  for j,n in enumerate(ex.map(worker,range(60))):print(j,n,flush=True)

