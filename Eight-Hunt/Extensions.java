import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
/** Test every single new black square of radius at most 200 for a fixed start. */
public class Extensions extends High {
 static final int R=200;
 record Part(int count,int best,List<Integer> sites,int fresh,long work){}
 Part test(Start a,int lane,int threads) {
    verify(a);
    int v=shift;
    init(a);
    int end=a.t()+104*300;
    int[] orig=new int[end], first=new int[401*401];
    byte[] dir=new byte[end];
    int m=0, p=O,d=0;
    for(int i=0;i<end;i++){
        if(r(p)>1015)throw new Error("prefix outside grid");
        // Last whole period is strictly beyond the box and moves away in x.
        if(i>=end-104 && x(p)*Integer.signum(x(O+v))<=R)throw new Error("need more periods");
        if(r(p)<=R && seen[p]==0){first[m++]=i;seen[p]=1;}
        bound=Math.max(bound,r(p));
        orig[i]=path[i]=p;dir[i]=(byte)d;turn[i]=grid[p];grid[p]^=1;
        d=(d+1-2*turn[i])&3;p+=D[d];
    }
    int j=end,best=-1,count=0,range=Math.max(bound,R);
    List<Integer> winners=new ArrayList<>();
    long startCost=cost;
    for(int k=m-1-lane;k>=0;k-=threads){
        int i=first[k];
        // Roll back to this site's first read. Earlier turns are unchanged.
        while(j>i)grid[orig[--j]]^=1;
        p=orig[i];
        if(grid[p]!=0)throw new Error("expected white");
        grid[p]=1;bound=range;
        int t=walk(i,p,dir[i],N);
        if(t<0)throw new Error("unresolved: "+pair(p));
        if(t>best){best=t;winners.clear();}
        if(t==best)winners.add(p);
        count++;
        for(int u=tail-1;u>=i;u--)grid[path[u]]^=1;
        if(grid[p]!=1)throw new Error("suffix undo failed");
        grid[p]=0;
    }
    return new Part(count,best,winners,m,cost-startCost);
 }
 static void scan(Start a,ExecutorService pool,int threads)throws Exception {
    List<Future<Part>> tasks=new ArrayList<>();
    for(int i=0;i<threads;i++){
        int lane=i;tasks.add(pool.submit(()->new Extensions().test(a,lane,threads)));
    }
    int fresh=-1,count=0,max=-1;
    long work=0;
    List<Integer> sites=new ArrayList<>();
    for(var f:tasks){
        Part r=f.get();
        if(fresh!=-1 && fresh!=r.fresh)throw new Error("inconsistent prefix");
        fresh=r.fresh;count+=r.count;work+=r.work;
        if(r.best>max){max=r.best;sites.clear();}
        if(r.best==max)sites.addAll(r.sites);
    }
    int total=401*401-a.z().length;
    if(fresh!=count || fresh>total || max<=a.t())throw new Error("check counts or compare untouched sites separately");
    System.out.println("base "+a);
    System.out.println("placements="+total+" replayed="+count+" never_read="+(total-count)+" unresolved=0 suffix_steps="+work);
    Collections.sort(sites);
    High checker=new High();
    for(int p:sites){
        int[] z=Arrays.copyOf(a.z(),a.z().length+1);z[z.length-1]=p;
        Start winner=new Start(max,z);
        checker.verify(winner);
        System.out.println("best "+pair(p)+" T="+max+" shift="+pair(O+checker.shift));
    }
 }
 public static void main(String[] args)throws Exception{
    int workers=args.length==0?4:Integer.parseInt(args[0]);
    var pool=Executors.newFixedThreadPool(workers);
    try{
        for(String line:Files.readAllLines(Path.of(args.length>1?args[1]:"pairs.txt")))scan(Start.read(line),pool,workers);
    }finally{pool.shutdown();}
 }
}
