from Rule import *
def rot(p,h):
 x,y=p;u,v=h
 return -v*x-u*y,u*x-v*y
def shift(p,h,cells):
 return {add(p,rot(z,h)) for z in cells}
for name,g in [('BX',B|{X}),('HX',H|{X}),('G',(CORE-{(-7,-8)})|{(-1,10),(-2,10),(-4,-9),(-4,-8)})]:
 w,_,_=play(g,((0,0),north),36000)
 st=''.join('L' if c else 'R' for p,h,c in w)
 seen=set();out=[]
 for i,(p,h,c) in enumerate(w[:11989]):
  if st.startswith('RRRLLLLRLLLL',i):
   d=shift(p,h,square(-1,-1))
   if not d&(seen|g):
    f=shift(p,h,D4)
    next_hit=next((j for j in range(i+12,len(w)) if w[j][0] in f),None)
    assert next_hit is not None
    v,bb,end=play(g|d,((0,0),north),next_hit+1)
    assert v[:i]==w[:i] and v[i+12:next_hit]==w[i+12:next_hit]
    assert ''.join('L' if col else 'R' for _,_,col in v[i:i+12])=='LLLLRLLLLRRR'
    assert v[next_hit][:2]==w[next_hit][:2] and v[next_hit][2]!=w[next_hit][2]
    assert (bb^play(g,((0,0),north),next_hit+1)[1])==f
    out.append((i,p,h,next_hit))
  seen.add(p)
 print(name,len(out),out)


