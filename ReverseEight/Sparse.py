"""Separate sparse check using complex coordinates. No input files required."""
import sys
sys.setrecursionlimit(3000)
common={-2+1j,2+7j,3+4j,4+4j,4+7j,5+5j,5+8j}
def check(initial,cap):
    p,d=0,1j
    board=initial.copy()
    suffix={}
    for t in range(12000):
        if t==400: entry=p,d
        left=p in board
        if t>=400:suffix.setdefault(p,left)
        board.symmetric_difference_update((p,))
        d*=1j if left else -1j
        p+=d
    hits=[]
    def walk(p,d,n,k):
        if n<=9:
            hits.append((k,p,d,{z for z,col in suffix.items() if col}))
        if k>=cap or n-9>cap-k:return
        q=p-d
        prev=suffix.get(q)
        for old in ((not prev,) if prev is not None else (True,False)):
            suffix[q]=old
            walk(q,d*(-1j if old else 1j),n+int(old)-int(bool(prev)),k+1)
        if prev is None:del suffix[q]
        else:suffix[q]=prev
    walk(*entry,sum(suffix.values()),0)
    if hits!=[(400,0,1j,initial)]:raise ValueError(hits)
    print("Sole start reproduced",sorted((int(z.real),int(z.imag)) for z in initial),flush=True)
for e in ({3+14j,4+11j},{7+11j,6+11j},{5+10j,5+14j}):
    check(common|e,640)
