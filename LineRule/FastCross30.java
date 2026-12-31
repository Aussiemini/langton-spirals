import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class FastCross30 {
 static final int M=LineRunner30.M,W=2*M;
 static int x(int z){return LineRunner30.x(z);}
 static int y(int z){return LineRunner30.y(z);}
 static int sign(int z){return 1-2*((x(z)+y(z))&1);}
 static int cost(int v){return Math.abs(((v+2)&3)-2);}
 static int[] core=Arrays.copyOf(LineRunner30.CELLS,9);
 static boolean core(int z){for(int p:core)if(p==z)return true;return false;}
 static String show(int[] a,int n){String s="";for(int i=0;i<n;i++)s+=LineRunner30.pair(a[i]);return s;}
 static class Problem {
   int id,J,omit,n,lo=M,hi=-M,nfree;
   int[] a=new int[12], col=new int[W],row=new int[W];
   boolean[] fx=new boolean[W],fy=new boolean[W];
   Problem(int id,int J,int omit){
     this.id=id;this.J=J;this.omit=omit;
     for(int i=0;i<9;i++)if(i!=omit)a[n++]=core[i];
     int[] seed=Later29.extras(id);
     for(int i=0;i<13;i++)if(i==omit||i>=9) {
       int z=seed[i];col[M+x(z)]+=sign(z);row[M+y(z)]+=sign(z);
     }
     int p=LineRunner30.CENTER,h=0;
     boolean[] b=new boolean[W*W];int[] last=new int[b.length];
     for(int z:seed)b[z]=true;
     for(int i=0;i<100000;i++){
       if(LineRunner30.radius(p)>=M-1)throw new Error("trace boundary");
       last[p]=i+1;h=(h+(b[p]?3:1))&3;b[p]=!b[p];p+=LineRunner30.DIRECTIONS[h];
     }
     for(int z=0;z<b.length;z++)if(last[z]>0 && last[z]<=J){
       fx[x(z)+M]=fy[y(z)+M]=true;nfree++;
     }
     for(int i=0;i<W;i++)if(fy[i]||cost(row[i])>0){lo=Math.min(lo,i-M);hi=Math.max(hi,i-M);}
   }
   int need(int[] r,boolean[] free){
      int t=0;for(int i=0;i<W;i++)if(!free[i])t+=cost(r[i]);return t;
   }
 }
 record Next(int z,int step,int cx,int cy){}
 static class Job {
   LineRunner30.Runner r=new LineRunner30.Runner();
   int[] seen=new int[W*W],a,col,row;int tag;
   Problem p;
   long[][] counts=new long[10][13];
   long[] opens=new long[10];
   int max=-1,mx=0;String best;
   void load(Problem t){p=t;a=p.a.clone();row=p.row.clone();col=p.col.clone();}
   void add(int q,int s){row[y(q)+M]+=s*sign(q);col[x(q)+M]+=s*sign(q);}
   void option(ArrayList<Next> out,int z,int t,int lower,int left,int cx,int cy) {
     int yy=y(z);
     if(seen[z]==tag)return;
     if(Math.abs(yy)>15 && Math.abs(x(z))>15 && cost(row[M+yy])==0 && cost(col[M+x(z)])==0)return;
     seen[z]=tag;
     if(t<=lower||core(z))return;
     int xx=x(z),v=sign(z),l=xx+M,k=yy+M;
     int vx=cx+(p.fx[l]?0:cost(col[l]-v)-cost(col[l]));
     int vy=cy+(p.fy[k]?0:cost(row[k]-v)-cost(row[k]));
     if(vx>left||vy>left)return;
     if(left==1&&vx==1&&vy==1){
       // Both axes of the final mark are forced. Recover the nonzero
       // lines by XOR of odd deficits. Check for a compatible sign.
       int ax=9,ay=9;
       for(int j=p.n;j<10;j++){
         int rx=x(a[j]),ry=y(a[j]);
         if(!p.fx[rx+M])ax^=rx;
         if(!p.fy[ry+M])ay^=ry;
       }
       if(!p.fx[l])ax^=xx;
       if(!p.fy[k])ay^=yy;
       int need=1-2*((ax+ay)&1);
       if(((col[ax+M]-(ax==xx?v:0)-need)&3)!=0 || ((row[ay+M]-(ay==yy?v:0)-need)&3)!=0)return;
       int target=LineRunner30.pos(ax,ay);
       if(core(target)||z==target)return;
       for(int j=p.n;j<10;j++)if(a[j]==target)return;
     }
     out.add(new Next(z,t,vx,vy));
   }
   void branch(Next q,int n){
     a[n]=q.z;add(q.z,-1);mx=Math.max(mx,Math.abs(x(q.z)));
     solve(n+1,q.step,q.cx,q.cy,null);add(q.z,1);
   }
   void solve(int n,int lower,int cx,int cy,ArrayList<Next> initial){
     if(cx>12-n||cy>12-n)return;
     counts[p.omit][n]++;
     int onset=r.run(a,n);
     if(onset<0){
        opens[p.omit]++;
        System.out.println("OPEN id="+p.id+" omit="+p.omit+" n="+n+" "+show(a,n));return;
     }
     if(n==12){if(onset>max){max=onset;best=show(a,n);}return;}
     int bx=15,by=15;
     for(int i=p.n;i<n;i++){bx=Math.max(bx,Math.abs(x(a[i])));by=Math.max(by,Math.abs(y(a[i])));}
     // Skip a new remote corner. CornerRays30 handles that case separately.
     var opts=initial!=null?initial:new ArrayList<Next>();
     if(++tag==0)throw new Error();
     for(int t=0;t<r.end;t++)option(opts,r.path[t],t,lower,11-n,cx,cy);
     // Certified infinite tail. Stop only once *all* reads have passed
     // both finite bands of eligible rows and columns in the direction of the shift.
     for(int k=1;;k++){
       boolean past=true;
       for(int t=r.end-104;t<r.end;t++){
         int yy=y(r.path[t])+k*r.vy;
         int xx=x(r.path[t])+k*r.vx;
         if((r.vy>0?yy<=by:yy>=-by)||(r.vx>0?xx<=bx:xx>=-bx))past=false;
         if(Math.abs(yy)>by && Math.abs(xx)>bx)continue;
         if(Math.abs(yy)>=M-1||Math.abs(xx)>=M-1)throw new Error("placement boundary");
         option(opts,LineRunner30.pos(xx,yy),t+104*k,lower,11-n,cx,cy);
       }
       if(past)break;
     }
     if(initial==null)for(Next q:opts)branch(q,n);
   }
 }
 record First(Problem p,Next q){}
 static void run(int nt,int id,int J,int from,int to)throws Exception {
   ArrayList<First> work=new ArrayList<>();
   var root=new Job();
   for(int o=from;o<=to;o++){
     var p=new Problem(id,J,o);root.load(p);
     for(int v=0;v<W;v++)if(Math.abs(v-M)>15 &&(p.fx[v]||p.fy[v]||p.row[v]!=0||p.col[v]!=0))throw new Error("outside");
     int cx=p.need(p.col,p.fx),cy=p.need(p.row,p.fy);
     if(cx!=1||cy!=1||cost(p.col[9+M])!=1||cost(p.row[9+M])!=1||p.fx[9+M]||p.fy[9+M])throw new Error();
     if(o==from)System.out.println("id="+id+" J="+J+" free="+p.nfree+" rowBand=["+p.lo+","+p.hi+"] costs="+cx+","+cy);
     var first=new ArrayList<Next>();
     root.solve(p.n,-1,cx,cy,first);
     for(var q:first)work.add(new First(p,q));
   }
   var next=new AtomicInteger();
   List<Future<Job>> fs=new ArrayList<>();
   try(var pool=Executors.newFixedThreadPool(nt)){
     for(int i=0;i<nt;i++)fs.add(pool.submit(()->{
        var w=new Job(); int j;
        while((j=next.getAndIncrement())<work.size()){if(j%125==0)System.out.println("work "+j+" / "+work.size()+" "+java.time.LocalTime.now());
           var z=work.get(j);w.load(z.p);w.branch(z.q,z.p.n);
        }return w;
     }));
     for(var f:fs){
       Job w=f.get();for(int o=0;o<=9;o++){
         for(int k=8;k<=12;k++)root.counts[o][k]+=w.counts[o][k];
         root.opens[o]+=w.opens[o];
       }
       if(w.max>root.max){root.max=w.max;root.best=w.best;}
       root.mx=Math.max(root.mx,w.mx);
     }
   }
   long all=0,open=0;
   for(int o=from;o<=to;o++){
     long[] v=root.counts[o];all+=v[12];open+=root.opens[o];
     System.out.println("omit="+o+" counts8to12="+Arrays.toString(Arrays.copyOfRange(v,8,13))+" open="+root.opens[o]);
   }
   System.out.println("done id="+id+" J="+J+" leaves="+all+" open="+open+" maxAbsX="+root.mx+" maxT="+root.max+" "+root.best);
 }
 public static void main(String[] args)throws Exception{
    int nt=Integer.parseInt(args[0]);
    run(nt,4,Integer.parseInt(args[3]),Integer.parseInt(args[1]),Integer.parseInt(args[2]));
 }
}
