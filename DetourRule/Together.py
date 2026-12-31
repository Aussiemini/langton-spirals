from Examples import *
d={(x,y) for x in (-6,-5) for y in (10,11)}
out={(x,y) for x in (-4,-3) for y in (10,11)}
for name,base,l,n,m,t,hit in [('B',B,1813,961,919,3017,4046),('H',H,1821,1025,887,3057,4066)]:
    for flag in [0,1]:
        g=base|({Y} if flag else {X})
        w,_,_=play(g,((0,0),north),5000)
        v,f=check(g|d,name+('Y' if flag else 'X'))
        a=t+flag*24
        b=hit+flag*28
        assert v[:a]==w[:a]
        assert word(w[a:a+12])=='RRRLLLLRLLLL' and word(v[a:a+12])=='LLLLRLLLLRRR'
        assert state(g|d,v[:a+12])^state(g,w[:a+12])==out
        assert v[a+12:b]==w[a+12:b] and v[b]!=w[b] and v[b][0] in out
        assert max(f.values())==12
        print('local transfer',name,flag,a,b)
        if not flag:
            j=l+8+n+29+m
            # The enlarged X cover itself supplies the entire reference future.
            certify(g|d,((0,0),north),l,n,m,v,g|d,f,j,0)
            old=v
        else:
            assert old[j:100000]==v[j+28:100028]
            print('permanent pair',name,j,j+28)
