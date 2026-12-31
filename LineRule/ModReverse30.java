import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

// Necessary conditions for exactly 8 of the 9 core, plus 4 arbitrary
// marks outside it. Start (0,0), north. The checkpoint must agree in
// pose and the entire future. Each flipped checkpoint cell is an edge
// from a column to a row. Completed endpoints cannot change again.
class ModReverse30 {
 static final int W=Later29.W,C=Later29.CENTER;
 static final int[] D=Later29.DIRECTIONS;
 static long edge(int z) {
   int x=Later29.x(z)+16,y=Later29.y(z)+16;
   if (x<0||x>=32||y<0||y>=32) throw new Error("bounds");
   return (1L<<x)|(1L<<(32+y));
 }
 static long neg(int p){return ((Later29.x(p)+Later29.y(p))&1)==0?0:edge(p);}
 static long[] negom=new long[9];
 static long[] omitted=new long[9];
 static {for(int i=0;i<9;i++) {omitted[i]=edge(Later29.CELLS[i]);negom[i]=neg(Later29.CELLS[i]);}}
 static final class Board {
   int id,k,J,p=C,h=0,n,ref;
   int[] square, fixed=new int[2048],change;
   long[] bits, suffix;long outside,high;long[] minus;
   Board(int id,int k){
     this.id=id;this.k=k;
     int[] g=Later29.extras(id);
     for(int i=9;i<13;i++){high^=neg(g[i])^(outside&edge(g[i]));outside^=edge(g[i]);}
     boolean[] a=new boolean[W*W]; int[] last=new int[W*W];
     for(int z:g)a[z]=true;
     for(int t=0;t<100000;t++){
       if(Later29.radius(p)>=510)throw new Error("edge");
       last[p]=t+1;h=(h+(a[p]?3:1))&3;a[p]^=true;p+=D[h];
     }
     J=Arrays.stream(last).filter(i->i>0).sorted().skip(k).findFirst().getAsInt()-1;
     Arrays.fill(a,false);for(int z:g)a[z]=true;
     p=C;h=0;
     for(int t=0;t<J;t++){h=(h+(a[p]?3:1))&3;a[p]^=true;p+=D[h];}
     var rest=new ArrayList<Integer>();
     for(int z=0;z<a.length;z++)if(last[z]>0&&last[z]<=J)rest.add(z);else if(a[z])fixed[n++]=z;
     if(rest.size()!=k)throw new Error();
     minus=new long[k];square=new int[k];change=new int[k];bits=new long[k];suffix=new long[k+1];
     // Consume low-degree endpoints first so constraints become active early.
     for(int j=0;j<k;j++){
       int[] deg=new int[64];
       for(int z:rest){deg[Later29.x(z)+16]++;deg[Later29.y(z)+48]++;}
       int score=9999,pick=0;
       for(int z:rest){int dx=deg[Later29.x(z)+16],dy=deg[Later29.y(z)+48];int sc=64*Math.min(dx,dy)+Math.max(dx,dy);if(sc<score){score=sc;pick=z;}}
       square[j]=pick;rest.remove(Integer.valueOf(pick));bits[j]=edge(pick);change[j]=a[pick]?-1:1;minus[j]=neg(pick)^(a[pick]?bits[j]:0);
     }
     for(int j=k-1;j>=0;j--)suffix[j]=suffix[j+1]|bits[j];
   }
 }
 static final class Worker{
   Board b;long kept,walks,steps,checks;int best=9999,at;long which;int[] start;
   Later29.Runner r;
   Worker(Board b,boolean replay){this.b=b;start=b.fixed.clone();if(replay)r=new Later29.Runner();}
   void visit(int j,long parity,long hi,int delta,long diff,int allowed,int owner){
     if(j==b.k&&(delta&3)!=3)return;
     long settled=~b.suffix[j];
     if(j==0||settled!=~b.suffix[j-1]){
       int viable=0;
       for(int v=allowed;v!=0;v&=v-1){
         int i=Integer.numberOfTrailingZeros(v);
         long q=(parity^omitted[i])&settled;
         long w=(hi^negom[i]^(parity&omitted[i]))&~q&settled;
         if(Integer.bitCount((int)q)+2*Integer.bitCount((int)w)<=4 && Long.bitCount(q>>>32)+2*Long.bitCount(w>>>32)<=4)viable|=1<<i;
       }
       if(viable==0)return;
       allowed=viable;
     }
     if(j==b.k){
       kept++; if(r==null)return;
       int n=b.n;
       for(int i=0;i<j;i++)if(((diff>>i&1)==1)^(b.change[i]<0))start[n++]=b.square[i];
       int t=r.run(start,n,b.p-D[b.h],b.h^2);
       if(t<0)throw new Error("unresolved "+b.id+" "+diff+" "+t);
       walks++;
       if(r.min<best){best=r.min;at=r.mint;which=diff;}
       if(r.min<=12)System.out.println("CHECK "+b.id+" "+diff+" "+r.min+" "+r.mint);
       return;
     }
     if(owner<0||j>=8||(owner>>j&1)==0)visit(j+1,parity,hi,delta,diff,allowed,owner);
     if(owner<0||j>=8||(owner>>j&1)!=0)visit(j+1,parity^b.bits[j],hi^b.minus[j]^(parity&b.bits[j]),delta+b.change[j],diff|1L<<j,allowed,owner);
   }
 }
 public static void main(String[] args)throws Exception{
  int nt=Integer.parseInt(args[0]);
  for(int i=1;i<args.length;i+=2){
   Board b=new Board(Integer.parseInt(args[i]),Integer.parseInt(args[i+1]));
   long total=0,walks=0,steps=0;int best=9999,at=0;long diff=-1;
   var q=new AtomicInteger();var fs=new ArrayList<Future<Worker>>();
   try(var pool=Executors.newFixedThreadPool(Math.max(1,nt))){
    for(int w=0;w<Math.max(nt,1);w++)fs.add(pool.submit(()->{
      var a=new Worker(b,nt>0);
      if(nt==0)a.visit(0,b.outside,b.high,0,0,511,-1);
      else for(int j;(j=q.getAndIncrement())<256;)a.visit(0,b.outside,b.high,0,0,511,j);
      return a;
    }));
    for(var f:fs){var a=f.get();total+=a.kept;walks+=a.walks;if(nt>0)steps+=a.r.steps;
     if(a.best<best){best=a.best;diff=a.which;at=a.at;}}
   }
   if(nt>0 && walks!=total)throw new Error();
   System.out.println("id="+b.id+" k="+b.k+" J="+b.J+" kept="+total+" checked="+walks+" steps="+steps+" min="+best+" diff="+diff+" at="+at+" "+java.time.LocalTime.now());
  }
 }
}
