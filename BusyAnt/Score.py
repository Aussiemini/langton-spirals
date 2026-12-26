from pathlib import Path
import csv
from Verify import verify
best={}
def offer(t,cells):
    n=len(cells)
    assert n==len(set(cells))
    r=max(max(map(abs,p)) for p in cells)
    if n<4 or n>9:return
    for R in (6,10,20,50,100,200):
        if r>R:continue
        old={6:440236,10:353829,20:357650,50:452471,100:513453,200:761850}[R]
        if R<=20 and n==6:old=422491
        if R<=20 and 7<=n<=8:old=440236
        if R<=50 and n==9:old=455518
        if (R==6 and n!=8) or (R==10 and n==4):continue
        if t>old and ((n,R) not in best or best[n,R][0]<t):best[n,R]=t,cells,old,r
for f in ('beam','large','wide','late'):
    for line in Path(f+'.log').read_text().splitlines():
        if not line or line.startswith('#'):continue
        n,R,t,*pairs=line.split()
        offer(int(t),[tuple(map(int,p.split(','))) for p in pairs])
for i,num in [(3,2),(4,1),(6,1)]:
    t,*pairs=Path('seeds.txt').read_text().splitlines()[i].split()
    z=[tuple(map(int,p.split(','))) for p in pairs]
    for j in range(1,num+1):
        assert (0,-1) not in z
        z=[(-y-1,x)for x,y in z]+[(0,0)]
        offer(int(t)+j,z)
checked={}
with open('results.csv','w',newline='') as out,open('starts.txt','w') as starts:
    w=csv.writer(out)
    w.writerow(['n','R','prior','T','gain','actual_radius','dx','dy','start'])
    for n,R in sorted(best,key=lambda x:(-x[1],-x[0])):
        t,z,old,r=best[n,R]
        txt=str(n)+': '+' '.join('%d,%d'%a for a in z)
        if txt not in checked:
            print(txt,file=starts)
            checked[txt]=verify(z)
        onset,shift=checked[txt]
        assert t==onset,(n,R,onset,t)
        print(n,R,t,shift,t-old,flush=True)
        w.writerow([n,R,old,t,t-old,r,*shift,txt])
print('starts',len(checked),'entries',len(best))
