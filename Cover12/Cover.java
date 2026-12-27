import java.util.*;
import java.util.concurrent.*;

public final class Cover {
    static final int W=512, M=W/2, CENTER=M*W+M, LIMIT=300_000;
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
        int run(int mask,int extra,int other) {
            radius=20;
            while (size>0) a[used[--size]]=0;
            for (int i=0;i<CELLS.length;i++) if ((mask&(1<<i))!=0) {
                a[CELLS[i]]=1; used[size++]=CELLS[i];
            }
            if (extra>=0) {
                if (a[extra]!=0) throw new AssertionError("Duplicate");
                a[extra]=1; used[size++]=extra;
            }
            if(other>=0){a[other]=1;used[size++]=other;}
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
    static int[] box;
    static String desc(int m,int i,int j){
        return describe(m,i)+(j<0?"":" + "+pair(j));
    }
    static class Batch {
        Runner a=new Runner();
        long checked,open;
        int best=-1;String slow;
        void test(int m,int i,int j){
            int t=a.run(m,i,j);
            checked++;
            if(t<0){System.out.println("OPEN "+t+" "+desc(m,i,j));open++;}
            if(t>best){best=t;slow=desc(m,i,j);}
        }
        void mask(int m){
            if(Integer.bitCount(m)==12)test(m,-1,-1);
            else for(int i=0;i<box.length;i++){
                if(Integer.bitCount(m)==11)test(m,box[i],-1);
                else for(int j=0;j<i;j++)test(m,box[i],box[j]);
            }
        }
    }
    static int shared(int m){
        int best=0;
        for(int seed:SEEDS)best=Math.max(best,Integer.bitCount(seed&m));
        return best;
    }
    public static void main(String[] args)throws Exception{
        int x0=Integer.parseInt(args[0]),y0=Integer.parseInt(args[1]),width=Integer.parseInt(args[2]);
        Set<Integer> inside=new HashSet<>();
        for(int p:CELLS)inside.add(p);
        List<Integer> out=new ArrayList<>();
        int local=0;
        for(int x=x0;x<x0+width;x++)for(int y=y0;y<y0+width;y++){
            if(Math.abs(x)>20||Math.abs(y)>20)throw new IllegalArgumentException();
            int p=pos(x,y);
            if(!inside.contains(p))out.add(p);
            for(int i=0;i<13;i++)if(CELLS[i]==p)local|=1<<i;
        }
        box=out.stream().mapToInt(i->i).toArray();
        Runner ctrl=new Runner();
        if(ctrl.run(0,-1,-1)!=9977)throw new AssertionError("blank");
        for(int m:SEEDS)if(ctrl.run(m,-1,-1)!=-2)throw new AssertionError("spiral");
        System.out.println("Controls passed. Outside union in box: "+box.length);
        List<Integer> jobs=new ArrayList<>();
        for(int m=8191;m>=0;m--)if(Integer.bitCount(m)==10){
            for(int seed:SEEDS)if(Integer.bitCount(seed&m)==10 && (m&~seed&~local)==0){jobs.add(m);break;}
        }
        int workers=8;
        var pool=Executors.newFixedThreadPool(workers);
        List<Future<Batch>> fs=new ArrayList<>();
        for(int z=0;z<workers;z++){
            final int start=z;
            fs.add(pool.submit(()->{
                Batch b=new Batch();
                for(int p=start;p<jobs.size();p+=workers){
                    b.mask(jobs.get(p));
                    if(start==0&&p%32==0)System.out.println(p+"/"+jobs.size()+" thread0 "+b.checked+" maximum "+b.best);
                }
                return b;
            }));
        }
        pool.shutdown();
        long total=0,steps=0,open=0;
        for(var f:fs){
            Batch b=f.get();total+=b.checked;open+=b.open;steps+=b.a.steps;
            System.out.println(b.checked+" "+b.best+" "+b.slow);
        }
        System.out.println("total="+total+" steps="+steps+" unresolved="+open);
    }
}

