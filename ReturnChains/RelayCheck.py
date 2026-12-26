from Relay import independent, sites
from DirectCheck import check, verify

def main():
    standard=verify(set(),9977)[0]
    t0=2017404
    tail,shift,base=verify(independent([0]),t0+798,standard)
    check(shift==(2,-2),'terminal drift')
    for indices in [[1],[0,3],[1,2,3],[4]*5,[2,0,5,3,1,6,0,7]]:
        onset=t0*len(indices)+49452*sum(indices)+798
        word,u,actual=verify(independent(indices),onset,standard)
        check((word,u)==(tail,shift),'tail')
        expected=bytearray()
        for q in indices:
            last=0
            for b,l in sites:
                b+=800
                expected+=base[last:b]+base[b:b+l]*q
                last=b
            expected+=base[last:t0]
        expected+=base[t0:]
        check(expected==actual,'prefix')
        print(indices,13*len(indices),onset,'turns matched',flush=True)

if __name__=='__main__':
    main()
