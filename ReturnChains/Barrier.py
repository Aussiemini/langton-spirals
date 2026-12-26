"""Necessary conditions for an arbitrary periodic crossing of the 64-periodic region."""
from collections import defaultdict
from Approaches import anchor, check
def graph(t,m):
    cells={}
    for w in range(-200,243):
        for r in range(w%2,m,2):
            bits={(u,w) in t for u in range(r,64,m)}
            if len(bits)==1:cells[r,w]=bits.pop()
    def good(r,w):
        # incoming for even w is (+1,+1) or (-1,-1)
        for x in (1,-1):
            y=x if w%2==0 else -x
            p=((r-x)%m,w-y)
            if p not in cells and -200<=p[1]<=242:continue
            dx,dy=(y,-x) if cells[r,w] else (-y,x)
            q=((r+dx)%m,w+dy)
            if q in cells or q[1]<-200 or q[1]>242:return True
        return False
    def viable():
        # Kosaraju passes on the directed graph of possible steps.
        # Each edge label is the actual increment in u.

        edges={}
        back=defaultdict(list)
        for r,w in cells:
            arcs=[]
            for dw in (-1,1):
                dx=dw if w%2 else -dw
                q=((r+dx)%m,w+dw)
                if q in cells:
                    arcs.append((q,dx))
                    back[q].append((r,w))
            edges[r,w]=arcs
        seen=set()
        order=[]
        for a in cells:
            if a in seen:continue
            stack=[(a,0)]
            while stack:
                p,end=stack.pop()
                if end:order.append(p)
                elif p not in seen:
                    seen.add(p)
                    stack.append((p,1))
                    stack.extend((q,0) for q,d in edges[p])
        seen.clear()
        kept=set()
        for a in reversed(order):
            if a in seen:continue
            group={a}
            stack=[a]
            seen.add(a)
            while stack:
                for q in back[stack.pop()]:
                    if q not in seen:
                        stack.append(q)
                        seen.add(q)
                        group.add(q)
            if any(p[1] in (-200,242) for p in group):
                kept.update(group)
                continue
            # A consistent potential would give zero net motion on every cycle.
            h={a:0}
            stack=[a]
            while stack:
                p=stack.pop()
                for q,d in edges[p]:
                    if q not in group:continue
                    if q not in h:
                        h[q]=h[p]+d
                        stack.append(q)
                    elif h[q]!=h[p]+d:
                        kept.update(group)
                        stack.clear()
                        break
        return kept
    while True:
        bad=[p for p in cells if not good(*p)]
        if not bad:bad=set(cells)-viable()
        if not bad:break
        for p in bad:del cells[p]
    import itertools
    levels=sorted({w for r,w in cells})
    return [(g[0],g[-1]) for k,r in itertools.groupby(levels,key=lambda a:a-levels.index(a)) if (g:=list(r))]

if __name__=='__main__':
    board,_=anchor()
    t={(u%64,w) for u,w in board if 384<=u<448}
    check(len(t)==4984 and all(-183<=w<=227 for r,w in t),'medium')
    for m,lo,hi in [(4,44,199),(8,46,196),(16,46,190),(32,80,170)]:
        intervals=graph(t,m)
        print('gcd',m,'surviving ranges',intervals)
        check(intervals==[(-200,lo-1),(hi+1,242)],'ranges')
