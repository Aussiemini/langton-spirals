from Lifetime29 import CORE,check
from collections import Counter
X=(9,-2);Y=(7,-6)
B={(-4,8),(2,9),(-2,8)};H={(-3,9),(-1,10),(-2,10)}
for name,T in zip(['A','M','O1','O2','O3','BX','BY','HY'],[{(-3,9),X,(-1,14),(-1,15)},B|{(4,1)},{(-3,9),X,(2,14),(1,15)},{(-3,9),X,(1,14),(-3,14)},H|{X},B|{X},B|{Y},H|{Y}]):
 tr,F=check(CORE|T,name)
 J=[7411,2862,7407,3997,3709,3669,2950,3014][['A','M','O1','O2','O3','BX','BY','HY'].index(name)]
 V=Counter(z for z,h,c in tr[:J])
 D={z for z in V if V[z]==F[z]}
 print(name,J,len(D),[(min(x[a] for x in D),max(x[a] for x in D),sorted({z[a] for z in CORE|T}-{z[a] for z in D})) for a in range(2)])
 axis,line,lo,hi,score={'A':(1,15,-19,18,1),'O1':(1,15,-19,18,1),'O2':(1,14,14,14,2),'M':(1,9,-15,10,-1),'BY':(1,9,-15,10,-1),'HY':(1,9,-15,10,1),'O3':(0,9,-19,10,-1),'BX':(0,9,-19,10,-1)}[name]
 assert all(z[axis]!=line for z in D)
 assert (sum((-1)**sum(z) for z in CORE|T if z[axis]==line)-score)%4==0
 if name!='O2':
  assert all(lo<=z[axis]<=hi for z in D|CORE|T)
  assert lo<=(-15 if axis==0 else -10) and hi>=(1 if axis==1 else -3)
 assert any(z[axis]==line and V[z]+1==F[z] and z==tr[J][0] for z in V)
