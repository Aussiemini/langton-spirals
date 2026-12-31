import java.util.*;
import java.util.concurrent.*;

public final class Later29 {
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
        int min, mint, lowCount; int run(int[] start,int n,int p,int d) {
            radius=20;
            while(size>0)a[used[--size]]=0;
            for(int i=0;i<n;i++){
              int q=start[i];if(a[q]!=0||radius(q)>20)throw new Error();
              a[q]=1;used[size++]=q;
            }
            min=n;mint=0;lowCount=0;int w=n;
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
                w+=1-2*(c&1);if(w<=13)lowCount++;if(w<min){min=w;mint=t;}
                if ((t&255)==0 && certificate(t)) {
                    end=t;
                    int gain=0; for(int j=t-104;j<t;j++)gain+=1-2*turn[j];
                    if(gain!=12)throw new AssertionError("gain "+gain);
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

static int[] extras(int k){
 int[] extras=switch(k){
 case 0 -> new int[]{pos(-3,9),pos(9,-2),pos(-1,14),pos(-1,15)};
 case 1 -> new int[]{pos(4,1),pos(-4,8),pos(2,9),pos(-2,8)};
 case 2 -> new int[]{pos(-3,9),pos(9,-2),pos(2,14),pos(1,15)};
 case 3 -> new int[]{pos(-3,9),pos(9,-2),pos(1,14),pos(-3,14)};
 case 4 -> new int[]{pos(-3,9),pos(9,-2),pos(-1,10),pos(-2,10)};
 default -> throw new Error();};
 int[] out=CELLS.clone(); System.arraycopy(extras,0,out,9,4);return out;
}
static void sweep(int k,int r,Runner rr,int part){
 int p=CENTER,d=0,T=100000;
 boolean[] b=new boolean[W*W];int[] last=new int[W*W];for(int z:extras(k))b[z]=true;
 for(int t=0;t<T;t++){
 if(radius(p)>=M-1)throw new Error("edge");last[p]=t+1; d=(d+(b[p]?3:1))&3;b[p]=!b[p];p+=DIRECTIONS[d];
 }
 int[] times=Arrays.stream(last).filter(a->a>0).sorted().toArray();
 int cut=times[r]-1;
 Arrays.fill(b,false);for(int z:extras(k))b[z]=true;
 p=CENTER;d=0;
 for(int t=0;t<cut;t++){d=(d+(b[p]?3:1))&3;b[p]=!b[p];p+=DIRECTIONS[d];}
 int[] fixed=new int[2048],free=new int[r];int n=0,m=0;
 for(int z=0;z<W*W;z++)if(last[z]>0 && last[z]<=cut)free[m++]=z;else if(b[z])fixed[n++]=z;
 if(m!=r)throw new Error();
 int lo=9999, loMask=0, loTime=0, hits=0,worst=0;long before=rr.steps;
 if(part==0)System.out.println("start "+k+" cut "+cut+" nfixed "+n+" r "+r+" "+java.time.LocalTime.now());
 int original=0;for(int j=0;j<r;j++)if(b[free[j]])original|=1<<j;int count13=0,other13=0,changed=9999,witness=-1,at=-1;for(int mask=part;mask<(1<<r);mask+=32){
 int len=n;for(int j=0;j<r;j++)if((mask&(1<<j))!=0)fixed[len++]=free[j];
 int t=rr.run(fixed,len,p-DIRECTIONS[d],d^2);
 if(t<0)throw new Error("no cert "+k+" "+mask+" "+t);
 if(mask==original && (rr.mint!=cut || rr.min!=13 || rr.lowCount!=1))throw new Error("bad original");
 if(mask!=original && rr.min<changed){changed=rr.min;witness=mask;at=rr.mint;}
 if(rr.min==13){count13++;if(mask!=original)other13++;}if(rr.min<lo){lo=rr.min;loMask=mask;loTime=rr.mint;}
 if(rr.min<=12){if(hits<5)System.out.println("match "+k+" "+mask+" "+rr.min+" "+rr.mint);hits++;}
 worst=Math.max(worst,rr.end);
 }
 System.out.println("result "+k+" "+cut+" part "+part+" thirteen "+count13+" changed13 "+other13+" trials "+(1<<(r-5))+" steps "+(rr.steps-before)+" worst "+worst+" min "+lo+" mask "+loMask+" time "+loTime+" changed "+changed+" witness "+witness+" at "+at+" hits "+hits+" "+java.time.LocalTime.now());
}
public static void main(String[] a){int bits=Integer.parseInt(a[0]);
 try(var pool=Executors.newFixedThreadPool(15)){
 var list=new ArrayList<Future<?>>();
 for(int i=0;i<160;i++){int id=i;list.add(pool.submit(()->sweep(id%5,bits,new Runner(),id/5)));}
 for(var f:list)try{f.get();}catch(Exception ex){throw new RuntimeException(ex);}
 }
 System.out.println("complete");}
}
