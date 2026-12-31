import java.util.*;
import java.util.concurrent.*;
class Gates {
 static int[] C={-10,-4,-6,-6,-5,-1,-4,-2,-3,-2,-3,1};
 static int[] E={-15,-8,-15,-7,-15,-3,-14,-4,-14,-3,-14,-2,-13,-4,-13,-3,-12,-9,-12,-8,-12,-1,-10,-7,-10,-2,-9,-10,-8,-7};
 static int W=1024,M=512;
 // Four possible lines. For each, both added marks must lie in its band.
 static int mask(int x,int y){
  int a=0;
  if(y>=-19&&y<=18)a|=1;
  if(y>=-15&&y<=10)a|=2;
  if(y==14)a|=4;
  if(x>=-19&&x<=10)a|=8;
  return a;
 }
 static boolean fits(int x,int y,int X,int Y){
  int m=mask(x,y)&mask(X,Y);
  if((m&1)!=0&&((y==15&&x%2!=0)^(Y==15&&X%2!=0))&&y!=Y)return true;
  if((m&2)!=0&&((y==9)^(Y==9)))return true;
  if((m&4)!=0&&(x-X)%2==0)return true;
  return (m&8)!=0&&x!=X&&((x==9&&y%2==0)||(X==9&&Y%2==0));
 }
 static class Job implements Runnable{
  int slot;
  Job(int j){slot=j;}
  PoolRunner.Runner r=new PoolRunner.Runner();
  int[] s=new int[12],seen=new int[W*W];int tag;
  int[][] sites=new int[2][W*W],time=new int[2][W*W];
  long[] counts=new long[3];int high=-1,far;String witness;
  int enumerate(int n,int after){
   int k=n-10,t=r.run(s,n);counts[k]++;
   if(t<0){System.out.println("OPEN "+n+" "+PoolRunner.show(Arrays.copyOf(s,n)));return 0;}
   if(t>high){high=t;witness=PoolRunner.show(Arrays.copyOf(s,n));}
   if(k==2)return 0;
   tag++;for(int j=0;j<n;j++)seen[s[j]]=tag;
   int c=0,X=PoolRunner.x(s[10]),Y=PoolRunner.y(s[10]);
   for(int j=0;;j++){
    boolean past=j>0;
    for(int i=j==0?0:r.end-104;i<r.end;i++){
     int x=PoolRunner.x(r.path[i])+j*r.vx,y=PoolRunner.y(r.path[i])+j*r.vy;
     if(x*Integer.signum(r.vx)<=19||y*Integer.signum(r.vy)<=19)past=false;
     if(mask(x,y)==0)continue;
     if(Math.abs(x)>=511||Math.abs(y)>=511)throw new Error("grid");
     int p=PoolRunner.pos(x,y);
     if(seen[p]==tag)continue;
     seen[p]=tag;
     if(i+104*j<=after||k==1&&!fits(X,Y,x,y))continue;
     far=Math.max(far,PoolRunner.radius(p));
     sites[k][c]=p;time[k][c++]=i+j*104;
    }
    if(past)break;
   }
   return c;
  }
  void solve(){
   int m=enumerate(10,-1);
   for(int a=0;a<m;a++){
    s[10]=sites[0][a];int k=enumerate(11,time[0][a]);
    for(int b=0;b<k;b++){s[11]=sites[1][b];enumerate(12,time[1][b]);}
   }
  }
  public void run(){
   for(int i=0;i<6;i++)s[i]=PoolRunner.pos(C[2*i],C[2*i+1]);
   int id=0;
   for(int m=0;m<32768;m++)if(Integer.bitCount(m)==4&&id++%60==slot){
    int n=6;for(int j=0;j<15;j++)if((m&(1<<j))!=0)s[n++]=PoolRunner.pos(E[2*j],E[2*j+1]);
    solve();
   }
   System.out.println("DONE "+slot+" "+counts[0]+" "+counts[1]+" "+counts[2]+" "+far+" "+high+" "+witness);
  }
 }
 public static void main(String[] args)throws Exception{
  try(var ex=Executors.newFixedThreadPool(15)){
   var fs=new ArrayList<Future<?>>();for(int i=args.length==0?0:Integer.parseInt(args[0]);i<60;i++){int slot=i;fs.add(ex.submit(()->new Job(slot).run()));}
   for(var f:fs)f.get();
  }
 }
}

