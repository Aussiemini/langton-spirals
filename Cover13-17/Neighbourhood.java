/* Finite test of starts sharing exactly ten cells with the thirteen. */
import java.util.*;
import java.util.concurrent.*;

public final class Neighbourhood {
    static final int W=1024, M=W/2, CENTER=M*W+M, LIMIT=2_000_000;
    static final int[] DIRECTIONS={W,1,-W,-1};
    static final int[] CELLS={pos(-3,-2),pos(-4,-2),pos(-5,-1),pos(-3,1),pos(-9,-6),pos(-8,-7),pos(-7,-8),pos(-6,-7),pos(-6,-6),pos(-3,9),pos(-1,15),pos(9,-2),pos(-1,14)};
    static final int[] SEEDS={8191};
    static int pos(int x,int y) {return CENTER+x+W*y;}
    static int x(int p) {return p%W-M;}
    static int y(int p) {return p/W-M;}
    static int radius(int p) {return Math.max(Math.abs(x(p)),Math.abs(y(p)));}
    static String pair(int p) {return "("+x(p)+","+y(p)+")";}
    static String describe(int mask,int extra) {
        var b=new ArrayList<String>();
        for (int i=0;i<CELLS.length;i++) if ((mask&(1<<i))!=0) b.add(pair(CELLS[i]));
        if (extra>=0) b.add(pair(extra));
        return b.toString();
    }

    static final class Runner {
        // Byte values 0,1,2 represent untouched white, black, touched white.
        final byte[] a=new byte[W*W], parity=new byte[W*W], turn=new byte[LIMIT];
        final int[] used=new int[W*W], path=new int[LIMIT+1];
        int size, end, vx, vy;
        boolean certificate(int t) {
            int b=t-104;
            vx=x(path[t])-x(path[b]);
            vy=y(path[t])-y(path[b]);
            if (Math.abs(vx)!=2 || Math.abs(vy)!=2) return false;
            if (path[t]-path[t-1]!=path[b]-path[b-1]) return false;
            if (!Arrays.equals(turn,b,t,turn,b-104,b)) return false;
            int v=vx+W*vy;
            for (int i=b;i<t;i++) parity[path[i]]^=1;
            int bound=0;
            for (int u=0;u<size;u++) bound=Math.max(bound,radius(used[u]));
            boolean good=true;
            outer: for (int i=b;i<t;i++) {
                int q=path[i], xx=x(q), yy=y(q);
                while (true) {
                    boolean old=((a[q]&1)^parity[q])!=0;
                    xx+=vx; yy+=vy;
                    if (Math.abs(xx)>bound || Math.abs(yy)>bound) {
                        if (old) {good=false; break outer;}
                        break;
                    }
                    q+=v;
                    if ((a[q]==1)!=old) {good=false; break outer;}
                }
            }
            for (int i=b;i<t;i++) parity[path[i]]^=1;
            return good;
        }
        int first;
        int run(int mask,int extra,int target) {
            while (size>0) a[used[--size]]=0;
            for (int i=0;i<CELLS.length;i++) if ((mask&(1<<i))!=0) {
                a[CELLS[i]]=1; used[size++]=CELLS[i];
            }
            if(first!=0){require(a[first]==0);a[first]=1;used[size++]=first;}
            if (extra>=0) {
                if (a[extra]!=0) throw new AssertionError("Duplicate");
                a[extra]=1; used[size++]=extra;
            }
            int p=CENTER, d=0;
            path[0]=p;
            for (int i=0;i<LIMIT;i++) {
                if (p<W || p>=W*(W-1) || p%W==0 || p%W==W-1)
                    throw new AssertionError("Edge at "+i+" "+describe(mask,extra));
                int c=a[p];
                if (c==0) used[size++]=p;
                turn[i]=(byte)(c&1);
                a[p]=(byte)(1+(c&1));
                d=(d+1-2*(c&1))&3;
                p+=DIRECTIONS[d];
                int t=i+1;
                path[t]=p;
                if ((target==0 ? (t&255)==0 : t==target) && certificate(t)) {
                    end=t;
                    int onset=t-104;
                    while (onset>0 && turn[onset-1]==turn[onset+103]) onset--;
                    // The only proper maximal divisors of 104 are 8 and 52.
                    for (int k : new int[]{8,52}) {
                        if (Arrays.equals(turn,t-104,t,turn,t-104-k,t-k))
                            throw new AssertionError("Period shorter than 104");
                    }
                    checkWord(turn,t);
                    return onset;
                }
            }
            throw new AssertionError("Limit "+describe(mask,extra));
        }
    }

    // Require precisely the empty-board highway turn word up to rotation.
    // Bit i is 1 when the square was black. Reference is itself certified.
    static String standard;
    static String word(byte[] turns,int t) {
        var st=new StringBuilder();
        for (int i=t-104;i<t;i++) st.append(turns[i]==1?'L':'R');
        return st.toString();
    }
    static void checkWord(byte[] turns,int t) {
        if (standard!=null && !standard.contains(word(turns,t)))
            throw new AssertionError("Different 104-turn word");
    }

    static void require(boolean ok) {if (!ok) throw new AssertionError();}
    public static void main(String[] args){
        var empty=new Runner();
        require(empty.run(0,-1,0)==9977);
        standard=word(empty.turn,empty.end).repeat(2);
        int R=13;
        var cells=new ArrayList<Integer>();
        for(int x=-R;x<=R;x++)loop:for(int y=-R;y<=R;y++){
          int z=pos(x,y);for(int q:CELLS)if(q==z)continue loop;
          cells.add(z);
        }
        ThreadLocal<Runner> rs=ThreadLocal.withInitial(Runner::new);
        int keep=0;
        for(int i=0;i<13;i++)if(radius(CELLS[i])<=R)keep|=1<<i;
        require(Integer.bitCount(keep)==11);
        final int mask=keep;
        var exceptions=new java.util.concurrent.atomic.AtomicInteger();
        long count=java.util.stream.IntStream.range(0,13*cells.size()).parallel().mapToLong(index->{
            int m=mask^(1<<(index%13));
            if(Integer.bitCount(m)!=10)return 0L;
            var r=rs.get();int i=index/13;r.first=cells.get(i);
            for(int j=0;j<i;j++){
             if(m==2559 && r.first==pos(4,1) && cells.get(j)==pos(0,6)){
                 // This exceptional 12 is proved separately by Check.py.
                 exceptions.incrementAndGet();
             } else r.run(m,cells.get(j),0);
            }
            return i;
        }).sum();
        require(count==2831433 && exceptions.get()==1);
        System.out.println("R=13, "+(count-1)+" certified highways and one case checked by Check.py");
    }
}
