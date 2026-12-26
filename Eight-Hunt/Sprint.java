import java.util.*;
import java.util.concurrent.*;
import java.nio.file.*;
class Sprint extends High {
 final int[] base=new int[3650000], times=new int[161000];
 final byte[] hd=new byte[3650000];
 static int workers=4;
 // Direction sign is 0 for north or east and 1 for south or west.
 // Horizontal and vertical moves alternate. Always check winners from zero in High.
 int quick(int start,int pos,int dir) {
   int i=start,p=pos,sign=dir>>1;
   final byte[] g=grid; final int[] z=path;
   z[i]=p;
   if((i&1)!=0){
      sign^=g[p]^1;g[p]^=1;
      p+=W-(sign<<12);z[++i]=p;
   }
   while(i+256<N && i-start<1600000 && r(p)<880){
      int end=i+256;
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
        outer:for(j=i-104;j<i;j++)for(int q=z[j];r(q)<=1015;q+=v)
          if((g[q]^flip[q])!=g[q+v]){ok=false;break outer;}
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
 // Undo the unmodified walk to each first visit. Only the new suffix changes.
 List<Start> children(Start s,int offset,int parts){
   init(s);int p=O,d=0,j=0,m=0,max=Math.min(s.t()+22000,base.length);
   int limit=Math.min(s.t()-floor,s.t());
   for(;j<max && r(p)<=1015;j++){
      if(r(p)<=200 && seen[p]==0){if(j>=limit)times[m++]=j;seen[p]=1;}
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
 static ThreadLocal<Sprint> h=ThreadLocal.withInitial(Sprint::new);
 public static void main(String[] a)throws Exception{
    int w=Integer.parseInt(a[0]);
    List<Start> beam=new ArrayList<>();
    for(var l:Files.readAllLines(Path.of(a[1])))if(!l.isBlank())beam.add(Start.read(l));
    int level=beam.get(0).z().length;
    var ex=Executors.newFixedThreadPool(workers);
    High judge=new High();
    try{
    for(int b=3;b<a.length;b++){
       level++;String[] opt=a[b].split(",");
       skip=Integer.parseInt(opt[0]);trials=Integer.parseInt(opt[1]);floor=Integer.parseInt(opt[2]);cap=Integer.parseInt(opt[3]);stride=Integer.parseInt(opt[4]);
       long then=System.nanoTime();
       int parts=Math.max(1,workers/beam.size());var tasks=new ArrayList<Future<List<Start>>>();
       for(var s:beam)for(int u=0;u<parts;u++){
         int r=u;tasks.add(ex.submit(()->h.get().children(s,r,parts)));
       }
       beam.clear();for(var task:tasks)beam.addAll(task.get());
       beam.sort(Comparator.comparingInt(Start::t).reversed());
       var set=new HashSet<Integer>();
       beam.removeIf(s->!set.add(s.t()/100));
       beam=new ArrayList<>(beam.subList(0,Math.min(w,beam.size())));
       for(int i=0;i<Math.min(12,beam.size());i++)judge.verify(beam.get(i));
       System.out.println(level+" "+beam.get(0)+" time "+(System.nanoTime()-then)/1e9+" count "+beam.size());
       Files.write(Path.of(a[2]+level+".txt"),beam.stream().map(Start::toString).toList());
    }
    }finally{ex.shutdown();}
 }
}
