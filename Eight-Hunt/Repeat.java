import java.util.*;
import java.util.concurrent.*;
import java.nio.file.*;
class Repeat extends High {
 final int[] base=new int[3650000], times=new int[161000];
 final byte[] hd=new byte[3650000];
 static int workers=11;
 final int[] index=new int[256],stamp=new int[256];int epoch;
 int quick(int start,int pos,int dir) {
   int i=start,p=pos,sign=dir>>1,lim=bound;
   final byte[] g=grid; final int[] z=path;
   z[i]=p;
   if((i&1)!=0){
      sign^=g[p]^1;g[p]^=1;
      p+=W-(sign<<12);z[++i]=p;
   }
   while(i+256<N && i-start<5000000 && r(p)<880){
      lim=Math.max(lim,r(p)+128); int end=i+256;
      do{
        sign^=g[p];g[p]^=1;p+=1-(sign<<1);z[++i]=p;
        sign^=g[p]^1;g[p]^=1;p+=W-(sign<<12);z[++i]=p;
      }while(i<end);
      int v=p-z[i-104];
      if((Math.abs(v)==4094 || Math.abs(v)==4098) && z[i-104]-z[i-208]==v && z[i-43]-z[i-147]==v){
        int j=i-1;while(j>=i-104 && z[j]-z[j-104]==v)j--;
        if(j>=i-104)continue;
        for(j=i-104;j<i;j++)flip[z[j]]^=1;
        boolean ok=true;
        int dd=Math.abs(v)==4098?1:-1;
        epoch++;
        outer:for(j=i-104;j<i;j++){
          int q=z[j],key=(((q>>11)-dd*q)*2+(q&1))&255;
          int stop=stamp[key]==epoch?index[key]:-1;
          if(stop>=0 && (v>0?q>=stop:q<=stop))continue;
          stamp[key]=epoch;index[key]=q;
          for(;q!=stop && r(q)<=lim;q+=v){
            if((g[q]^flip[q])!=g[q+v]){ok=false;break outer;}
          }
        }
        for(j=i-104;j<i;j++)flip[z[j]]^=1;
        if(!ok)continue;
        tail=i;cost+=i-start;
        int u=i-104;
        while(u>0 && z[u-1]+v==z[u+103])u--;
        return u==0?0:u+1;
      }
   }
   tail=i;cost+=i-start;unknown++;return -1;
 }
 static int skip,trials,floor,cap,stride;
 List<Start> children(Start s,int offset,int parts){
   init(s);int p=O,d=0,j=0,m=0,max=Math.min(s.t()+31200,base.length);
   int limit=Math.min(s.t()-floor,s.t());
   for(;j<max && r(p)<=1015;j++){
      bound=Math.max(bound,r(p)); if(r(p)<=200 && seen[p]==0){if(j>=limit)times[m++]=j;seen[p]=1;}
      path[j]=base[j]=p;hd[j]=(byte)d;
      d=(d+1-(grid[p]<<1))&3;grid[p]^=1;p+=D[d];
   }
   var pool=new PriorityQueue<Start>(Comparator.comparingInt(Start::t));
   for(int k=skip+offset*stride;k<m && k<skip+trials*stride;k+=parts*stride){
      int i=times[m-1-k];
      while(j>i)grid[base[--j]]^=1;
      p=base[i];grid[p]=1;
      int t=quick(i,p,hd[i]);
      for(int h=tail-1;h>=i;h--)grid[path[h]]^=1;
      grid[p]=0;attempt++;
      if(t>0 && (pool.size()<cap || pool.peek().t()<t)){
         int[] z=Arrays.copyOf(s.z(),s.z().length+1);z[z.length-1]=p;
         if(pool.size()==cap)pool.remove();pool.add(new Start(t,z));
      }
   }
   return new ArrayList<>(pool);
 }
 static List<Repeat> engines=Collections.synchronizedList(new ArrayList<>());static ThreadLocal<Repeat> h=ThreadLocal.withInitial(()->{Repeat d=new Repeat();engines.add(d);return d;});

 public static void main(String[] a)throws Exception{
    var ex=Executors.newFixedThreadPool(workers);
    try{
      skip=0;trials=160801;floor=5200000;cap=1;stride=1;
      var judge=new High();
      for(var name:a){
        for(String l:Files.readAllLines(Path.of(name))){
          Start s=Start.read(l);
          var tasks=new ArrayList<Future<List<Start>>>();
          long pre=engines.stream().mapToLong(g->g.attempt).sum();
          for(int u=0;u<workers;u++){
            int r=u;tasks.add(ex.submit(()->h.get().children(s,r,workers)));
          }
          Start best=s;
          for(var task:tasks)for(Start t:task.get())if(t.t()>best.t())best=t;
          judge.verify(best);
          long cut=engines.stream().mapToLong(g->g.unknown).sum();
          if(cut>0)throw new Error("cutoff");
          System.out.println((engines.stream().mapToLong(g->g.attempt).sum()-pre)+" "+best);
        }
      }
    }finally{ex.shutdown();}
 }
}
