"""Add four routed launches to the earlier nine-return board."""
from pathlib import Path

def load(name):
    return {tuple(map(int,l.split())) for l in Path(__file__).with_name(name).read_text().splitlines()}

SEED = ((2,4),(1,2),(0,4),(0,0),(1,5),(1,1),(2,0),
        (0,6),(2,3),(-1,3),(0,5),(1,0),(-1,2))

def point(u,w):
    assert (u-w)%2==0
    return (w-u)//2,(w+u)//2

def add(board,u,w,d,level,end,v):
    prefix = 'W' if d==0 else ''
    a,b=u-len(prefix),w-len(prefix)
    path = (prefix+'SW'*((a-level)//2)
            +('SE' if b<end else 'NW')*(abs(end-b)//2)
            +'NE'*((v-level)//2))
    for c in path:
        e='NESW'.index(c)
        assert (d-e)%2==1
        if (d-e)%4==1:
            board.add(point(u,w))
        u+=(1,1,-1,-1)[e]
        w+=(-1,1,1,-1)[e]
        d=e
    assert (u,w,d)==(v,end,1)
    x,y=point(u,w)
    board.update((x-b,y+a) for a,b in SEED)

def build(count=4):
    board=load('base.txt')
    for route in [(209,127,0,-130,182,-34),(24,160,3,-140,-176,-32),
                  (24,-154,3,-150,206,-32),(24,222,3,-160,122,-34)][:count]:
        add(board,*route)
    if count>=3: board.difference_update({(-7,-147),(145,15)})
    if count>=4: board.difference_update({(136,-14),(131,-9)})
    return board

if __name__=='__main__':
    board=build()
    assert board==load('f4.txt')
    print('Reconstructed',len(board),'fixed black squares.')
