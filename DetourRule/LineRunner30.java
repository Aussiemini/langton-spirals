import java.util.*;
import java.util.concurrent.*;

public final class LineRunner30 {
    static final int W=1024, M=W/2, CENTER=M*W+M, LIMIT=600_000;
    static final int[] DIRECTIONS={W,1,-W,-1};
    static final int[] CELLS={pos(-3,-2),pos(-4,-2),pos(-5,-1),pos(-3,1),pos(-9,-6),pos(-8,-7),pos(-7,-8),pos(-6,-7),pos(-6,-6),pos(4,1),pos(-4,8),pos(2,9),pos(-2,8)};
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
        int size, end, vx, vy, radius; long steps;
        boolean certificate(int t) {
            int b=t-104;
            vx=x(path[t])-x(path[b]);
            vy=y(path[t])-y(path[b]);
            if (Math.abs(vx)!=2 || Math.abs(vy)!=2) return false;
            if (path[t]-path[t-1]!=path[b]-path[b-1]) return false;
            if (!Arrays.equals(turn,b,t,turn,b-104,b)) return false;
            int v=vx+W*vy;
            for (int i=b;i<t;i++) parity[path[i]]^=1;
            boolean good=true;
            outer: for (int i=b;i<t;i++) {
                int q=path[i], xx=x(q), yy=y(q);
                while (true) {
                    boolean old=((a[q]&1)^parity[q])!=0;
                    xx+=vx; yy+=vy;
                    if (Math.abs(xx)>radius || Math.abs(yy)>radius) {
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
        int run(int[] start,int n) {
            radius=20;
            while(size>0)a[used[--size]]=0;
            for(int i=0;i<n;i++){
              int q=start[i];if(a[q]!=0||radius(q)>=M-1)throw new Error();
              radius=Math.max(radius,radius(q));a[q]=1;used[size++]=q;
            }
            int p=CENTER, d=0;
            path[0]=p;
            for (int i=0;i<LIMIT;i++) {
                if (p<W || p>=W*(W-1) || p%W==0 || p%W==W-1)
                    {steps+=i;return -1;}
                int c=a[p];
                if (c==0) { used[size++]=p;radius=Math.max(radius,radius(p)); }
                turn[i]=(byte)(c&1);
                a[p]=(byte)(1+(c&1));
                d=(d+1-2*(c&1))&3;
                p+=DIRECTIONS[d];
                int t=i+1;
                path[t]=p;
                if ((t&255)==0 && certificate(t)) {
                    end=t;
                    int onset=t-104;
                    while (onset>0 && turn[onset-1]==turn[onset+103]) onset--;
                    // The only proper maximal divisors of 104 are 8 and 52.
                    for (int k : new int[]{8,52}) {
                        if (Arrays.equals(turn,t-104,t,turn,t-104-k,t-k))
                            throw new AssertionError("Period shorter than 104");
                    }
                    steps+=t;return onset;
                }
            }
            steps+=LIMIT;return -2;
        }
    }

}
