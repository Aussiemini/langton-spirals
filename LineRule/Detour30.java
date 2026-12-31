import java.util.*;
import java.util.concurrent.*;

public final class Detour30 {
    static final int W=512, M=W/2, CENTER=M*W+M, LIMIT=600_000;
    static final int[] DIRECTIONS={W,1,-W,-1};
    static int pos(int x,int y) {return CENTER+x+W*y;}
    static int x(int p) {return p%W-M;}
    static int y(int p) {return p/W-M;}
    static int radius(int p) {return Math.max(Math.abs(x(p)),Math.abs(y(p)));}
    static String pair(int p) {return "("+x(p)+","+y(p)+")";}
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

// All four non-core marks for each reference, then all 12 detour marks.
static final int[] UNIVERSE = {
pos(-3,-2),pos(-4,-2),pos(-5,-1),pos(-3,1),pos(-9,-6),pos(-8,-7),pos(-7,-8),pos(-6,-7),pos(-6,-6),
pos(-3,9),pos(9,-2),pos(-1,14),pos(-1,15),pos(4,1),pos(-4,8),pos(2,9),pos(-2,8),
pos(2,14),pos(1,15),pos(1,14),pos(-3,14),pos(-1,10),pos(-2,10),
pos(-4,-10),pos(-3,-10),pos(-3,-9),pos(2,7),pos(0,6),pos(1,7),pos(0,5),pos(1,6),
pos(0,1),pos(-1,1),pos(-4,-6),pos(-5,-6)};
static long bits(int... ii){long m=0; for(int i:ii)m|=1L<<i;return m;}
static final long CORE=511,DET=((1L<<12)-1)<<23,ALL=(1L<<35)-1;
static final long[] COVER = {bits(9,10,11,12),bits(13,14,15,16),bits(9,10,17,18),bits(9,10,19,20),bits(9,10,21,22)};
static long[] sources=new long[5];
static String show(long m){String s="";for(int i=0;i<35;i++)if((m&(1L<<i))!=0)s+=pair(UNIVERSE[i]);return s;}
static final class Work{
  Runner r=new Runner();int[] a=new int[12]; long n,open,best;int max=-1;
  void search(int l,long mask,long todo,int branch){
   if(l==12){
     for(int j=0;j<branch;j++)if((mask&~sources[j])==0)return;
     int t=r.run(a,12);n++;
     if(t<0){open++;System.out.println("OPEN "+t+" "+mask+" "+show(mask));}
     if(t>max||t==max&&mask<best){max=t;best=mask;}
     return;
   }
   while(Long.bitCount(todo)>=12-l){
    long bit=todo&-todo;todo^=bit;
    a[l]=UNIVERSE[Long.numberOfTrailingZeros(bit)];
    search(l+1,mask|bit,todo,branch);
   }
  }
  void batch(long c,int branch){
   int l=0;for(int i=0;i<9;i++)if((c&(1L<<i))!=0)a[l++]=UNIVERSE[i];
   search(l,c,sources[branch]&~CORE,branch);
  }
}
public static void main(String[] args)throws Exception{
 if(Arrays.stream(UNIVERSE).distinct().count()!=35)throw new Error();
 int nt=Integer.parseInt(args[0]), low=Integer.parseInt(args[1]), high=Integer.parseInt(args[2]);
 for(int i=0;i<5;i++)sources[i]=CORE|COVER[i]|DET;
 final int offset;
 switch(args[3]) {
 case "all" -> {offset=0;sources=new long[]{ALL};}
 case "family" -> {offset=0;}
 case "base" -> {offset=0;sources=new long[]{ALL^DET};}
 case "detour3" -> {offset=6;sources=Arrays.copyOf(sources,7);sources[5]=ALL^DET;sources[6]=sources[5]|bits(23,24,25);}
 case "pairs" -> {offset=6;sources=Arrays.copyOf(sources,8);sources[5]=ALL^DET;sources[6]=sources[5]|bits(31,32);sources[7]=sources[5]|bits(33,34);}
 case "five" -> {offset=6;sources=Arrays.copyOf(sources,7);sources[5]=ALL^DET;sources[6]=sources[5]|bits(26,27,28,29,30);}
 default -> throw new IllegalArgumentException("unknown selection");
 }
 long grand=0,unresolved=0;
 try(var pool=Executors.newFixedThreadPool(nt)){
  for(int c=high;c>=low;c--){
   var fs=new ArrayList<Future<Work>>();
   var next=new java.util.concurrent.atomic.AtomicInteger(512*offset);
   int want=c;
   for(int w=0;w<nt;w++)fs.add(pool.submit(()->{
     Work work=new Work();int i;
     while((i=next.getAndIncrement())<512*sources.length){
       if(Integer.bitCount(i%512)==want)work.batch(i%512,i/512);
     }return work;
   }));
   long n=0,open=0,best=0,steps=0;int max=-1;
   for(var f:fs){
    Work a=f.get(); n+=a.n;open+=a.open;steps+=a.r.steps;
    if(a.max>max||a.max==max&&a.best<best){max=a.max;best=a.best;}
   }
   grand+=n;unresolved+=open;
   System.out.println("core="+c+" trials="+n+" open="+open+" steps="+steps+" max="+max+" "+best+" "+show(best)+" "+java.time.LocalTime.now());
  }
 }
 System.out.println("completed "+args[3]+" "+grand+" unresolved "+unresolved);
}
}
