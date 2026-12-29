import java.util.*;
import java.util.concurrent.*;

public final class SplitBox29 {
    static final int W=512, M=W/2, CENTER=M*W+M, LIMIT=600_000;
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
              int q=start[i];if(a[q]!=0||radius(q)>20)throw new Error();
              a[q]=1;used[size++]=q;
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

 static final int[] union=SplitRays29.CELLS;
 static int[] pool(){
   var q=new LinkedHashSet<Integer>();
   for(int z:union)q.add(pos(SplitRays29.x(z),SplitRays29.y(z)));
   int p=CENTER,d=0;var b=new HashSet<Integer>();
   for(int i=0;i<9;i++)b.add(CELLS[i]);
   for(int t=0;t<=200;t++){
      q.add(p); if(b.add(p))d=(d+1)&3;else{d=(d+3)&3;b.remove(p);}p+=DIRECTIONS[d];
   }
   q.add(pos(-3,3));q.add(pos(-2,9));
   for(int i=0;i<9;i++)q.remove(CELLS[i]);
   return q.stream().mapToInt(i->i).toArray();
 }
 static String show(int[] a){String s="";for(int p:a)s+=pair(p);return s;}
 static final int[] opts=pool();
 static class Work{
   Runner r=new Runner();
   long n,open; int max=-1;String slowest;
   void batch(int omit,int i){
      int[] a=new int[12];int u=0;
      for(int j=0;j<9;j++)if(j!=omit)a[u++]=CELLS[j];
      a[8]=opts[i];
      for(int j=i+1;j<opts.length;j++)for(int k=j+1;k<opts.length;k++)for(int l=k+1;l<opts.length;l++){
         a[9]=opts[j];a[10]=opts[k];a[11]=opts[l];
         int t=r.run(a,12);n++;
         if(t<0){open++;System.out.println("OPEN "+t+" "+show(a));}
         if(t>max){max=t;slowest=show(a);}
      }
   }
 }
 public static void main(String[] args)throws Exception{
  System.out.println(opts.length+" "+show(opts));
  int nt=Integer.parseInt(args[0]);
  var index=new java.util.concurrent.atomic.AtomicInteger();
  var progress=new java.util.concurrent.atomic.AtomicLong();
  var results=new ArrayList<Future<Work>>();
  try(var pool=Executors.newFixedThreadPool(nt)){
   for(int w=0;w<nt;w++)results.add(pool.submit(()->{
    var a=new Work();int z;
    while((z=index.getAndIncrement())<9*(opts.length-3)){
     long m=a.n;a.batch(z%9,z/9);long n=progress.addAndGet(a.n-m);
     if(n/2000000>(n-a.n+m)/2000000)System.out.println("processed "+n+" "+java.time.LocalTime.now());
    }return a;}));
  }
  int max=-1;String best="";long count=0,open=0;
  for(var f:results){var a=f.get();count+=a.n;open+=a.open;if(a.max>max){max=a.max;best=a.slowest;}}
  int h=opts.length;if(count!=9L*h*(h-1)*(h-2)*(h-3)/24)throw new Error();
  System.out.println("Total="+count+" open="+open+" max="+max+" "+best);
 }
}
