from Verify import parse,DIRECTIONS
from pathlib import Path
z=parse(Path("starts.txt").read_text().splitlines()[0])
todo=set(z)
black=set(z)
x=y=d=0
for t in range(2675732):
    p=x,y
    if p in todo:
        print(p,t)
        todo.remove(p)
        if not todo:break
    d=(d+(-1 if p in black else 1))%4
    black^={p}
    dx,dy=DIRECTIONS[d]
    x+=dx
    y+=dy
