if not __debug__: raise SystemExit('Run without -O.')
S={-3-2j,-4-2j,-5-1j,-3+1j,-9-6j,-8-7j,-7-8j,-6-7j,-6-6j}
M=S|{4+1j,-4+8j,2+9j,-2+8j}
A=S|{-3+9j,-1+15j,9-2j,-1+14j}
def walk(s,n):
 z,d,B=0,1j,s.copy()
 res=[]
 for i in range(n):
  res.append((z,d,z in B))
  d*=1j if z in B else -1j;B^={z};z+=d
 return res
from itertools import product
def sep(z,v,s):
 for x,w,b,a,c in [(z.real,v.real,s.real,-20,18),(z.imag,v.imag,s.imag,-16,16)]:
  if b>=0 and x<(a if b==0 else c) and w<=0:return True
  if b<=0 and x>=(c if b==0 else a) and w>=0:return True
 return False
def fold(z):
 x,y=z.real,z.imag
 return z-complex(-4 if x< -20 else 4 if x>=18 else 0,-4 if y< -16 else 4 if y>=16 else 0)
def check(s,t,st):
 traces=walk(s,t+5225)
 lap=traces[t:]
 assert lap[0][:2]==(33+6j,1) and lap[-1][:2]==(37+6j,1)
 pos=4
 for l,((i,a),k) in enumerate(zip(st,[1,1,1,2,1,1,1,1,1,1,2,1,1,1],strict=True)):
  nxt=st[l+1][0] if l+1<len(st) else 5224
  D=lap[i+32][0]-lap[i][0]
  assert D in {4,-4,4j,-4j}
  assert i+32*a<=nxt
  for j in range(i,i+32*(a-1)+1):
   z,d,c=lap[j];assert lap[j+32][0]==z+D and lap[j+32][1]==d
   if j<i+32*(a-1):assert lap[j+32][2]==c
  end=pos+k*D
  for dx,dy in product([-4,0,4],repeat=2):
   u=complex(dx,dy)
   # Compare each side at m=0. An unpaired tail repeats with velocity end.
   for z,d,c in lap[i:i+32]:
    for offset,q,offset2,q2 in [(u,a,pos,a+k),(pos,a+k,u,a)]:
     h=(offset-offset2)/D
     if h.imag:
      for j in range(q):
       assert sep(z+offset+j*D,pos,u)
      assert sep(z+offset+(q-1)*D,end,u)
      # ensure transverse miss
      def ortho(p):
       if D.real:return complex({-4:-21,0:0,4:18}[dx],p.imag)
       else:return complex(p.real,{-4:-17,0:0,4:16}[dy])
      assert sep(ortho(z+offset),pos,u)
     else:
      h=int(h.real)
      assert q+h>=0 and q2-h>=0
      # left unmatched indices; right unmatched indices, based on endpoint
      for j in range(max(0,-h)):assert sep(z+offset+j*D,pos,u)
      for j in range(max(0,q+h-q2)):assert sep(z+offset+(q-1-j)*D,end,u)
   if end!=u:
    for z,d,c in lap[i+32*a:nxt]:
     assert sep(z+u,end,u) and sep(z+end,end,u)
  pos=end
 assert pos==4
 def count(seq):
  r={}
  for z,d,c in seq:r.setdefault(z,[]).append(c)
  return r
 P=count(traces[:t]);L=count(lap[:-1])
 assert all(z!=fold(z) for z in L)
 R=lambda z:max(abs(z.real),abs(z.imag))
 r=int(max(4+max(map(R,set(P)|s)),max(map(R,L))))
 freq={}
 for x,y in product(range(-r,r+1),repeat=2):
  z=complex(x,y);w=P.get(z,[])[:];u=z
  while u!=fold(u):
   w.extend(L.get(u,[]));u=fold(u)
  assert w and w[0]==(z in s) and all(a!=b for a,b in zip(w,w[1:]))
  freq[z]=len(w)
 assert r==46 and [freq[complex(x,43)] for x in [2,3]]==([7,9] if s==A else [2,3])
 # The same counts hold at y=47+4j for j>=0, by folding.
 assert freq[0]==(15 if s==A else 8)
 assert max(freq.values())==(17 if s==A else 12)
 assert max(n for z,n in freq.items() if R(z)>r-4)==12
 if s==A: assert {z for z,n in freq.items() if n==17}=={1,3-2j}
 print(t,r,freq[0],max(freq.values()),[z for z,n in freq.items()if n==max(freq.values())][:8],max(n for z,n in freq.items()if R(z)>r-4))
check(A,24409,[(0,6),(257,5),(578,7),(974,16),(1555,6),(1832,9),(2180,7),(2489,7),(2885,6),(3155,8),(3490,16),(4183,7),(4441,9),(4888,8)])
check(M,23381,[(0,6),(257,5),(546,7),(942,16),(1523,6),(1800,9),(2148,7),(2457,7),(2853,5),(3155,8),(3490,16),(4183,7),(4441,9),(4888,8)])

