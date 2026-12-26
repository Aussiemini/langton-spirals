"""Regenerate all data from the accompanying ReturnChains code and f4.txt."""
import sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parent.parent/'ReturnChains'))
from core import moving,simulate,check
from Build import load
from Approaches import uv

def save(name,rows,header=''):
    Path(name+'.txt').write_text(header+''.join(' '.join(map(str,row))+'\n' for row in rows),encoding='ascii')

t=1640000
h=1536783
states,p,_=simulate(load('f4.txt')|{moving(0)},2010748,[(t,1),(h,1)])
black,z,d=states[t]
check((uv(z),d)==((280,172),0),'entry')
b={uv(s) for s in black}
save('entry',sorted(z for z in b if z[0]<384))
band={(u%64,w) for u,w in b if 384<=u<448}
check(len(band)==4984,'band')
save('medium',sorted(band),'64\n')
seen=set(p[:t])
marks=[]
for i in range(t,2010748):
    z=p[i]
    if z not in seen and uv(z)[0]<384:
        marks.append((i,*uv(z)))
        seen.add(z)
check(len(marks)==12927,'mark count')
save('marks',marks)
def rotate(z):
    u,w=uv(z)
    return 1920-u,240-w
black,z,d=states[h]
check((rotate(z),d)==((737,101),1),'control')
save('control',sorted(z for z in map(rotate,black) if z[0]<832))
print('Rebuilt search inputs')
