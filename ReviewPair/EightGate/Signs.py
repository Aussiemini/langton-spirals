"""Check all eight local moves and the four pair predicates."""
from itertools import product
if not __debug__:raise RuntimeError("Run with assertions enabled")
def potential(x,y,h,a,r):
 k=(y,x)[a]
 return (h,1-h)[a]*(k==r)+2*(k>r)
for h,e in product(range(4),[-1,1]):
 x,y=h%2,0
 H=(h+e)%4
 dx,dy=[(0,1),(1,0),(0,-1),(-1,0)][H]
 for axis,line in product(range(2),range(-2,4)):
  delta=potential(x+dx,y+dy,H,axis,line)-potential(x,y,h,axis,line)
  change=e*(-1)**(x+y)*((y,x)[axis]==line)
  assert (change-delta)%4==0
print('All eight local moves preserve both adjusted scores.')
def residue(a,b,lo,hi,line,k):
 # Each element is a line coordinate and the parity of the other coordinate.
 if not(lo<=a[0]<=hi and lo<=b[0]<=hi):return False
 return (sum(1 if (x+y)%2==0 else -1 for x,y in [a,b] if x==line)-k)%4==0
for a,b in product(product(range(-21,22),range(2)),repeat=2):
 x,u=a;y,v=b
 assert residue(a,b,-19,18,15,1)==(-19<=x<=18 and -19<=y<=18 and x!=y and ((x==15 and u==1) or (y==15 and v==1)))
 assert any(residue(a,b,-15,10,9,k) for k in [-1,1])==(-15<=x<=10 and -15<=y<=10 and ((x==9)^(y==9)))
 assert residue(a,b,14,14,14,2)==(x==y==14 and u==v)
 assert residue(a,b,-19,10,9,-1)==(-19<=x<=10 and -19<=y<=10 and x!=y and ((x==9 and u==0) or (y==9 and v==0)))
print('All local sign and band tests agree.')
