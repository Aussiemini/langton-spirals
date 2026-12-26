import java.util.*;
import java.nio.file.*;
class High {
 static final int W=2048,M=1024,O=M*W+M,N=5200000;
 static final int[] D={W,1,-W,-1};
 static int x(int p){return p%W-M;}
 static int y(int p){return p/W-M;}
 static int r(int p){return Math.max(Math.abs(x(p)),Math.abs(y(p)));}
 static String pair(int p){return x(p)+","+y(p);}
 static int point(String s){String[] a=s.split(",");return O+Integer.parseInt(a[0])+W*Integer.parseInt(a[1]);}
 record Start(int t,int[] z){
   static Start read(String s){String[] p=s.split(" ");return new Start(Integer.parseInt(p[0]),Arrays.stream(p).skip(1).mapToInt(High::point).toArray());}
   int radius(){int b=0;for(int p:z)b=Math.max(b,r(p));return b;}
   public String toString(){StringBuilder s=new StringBuilder(""+t);for(int p:z)s.append(" "+pair(p));return s.toString();}
 }
 final byte[] grid=new byte[W*W],seen=new byte[W*W],flip=new byte[W*W],turn=new byte[N];
 final int[] path=new int[N+1];
 int bound,tail,shift;
 long cost,attempt,unknown;
 boolean certificate(int t){
    int s=t-104;
    if(path[s]-path[s-1]!=path[t]-path[t-1]||Math.abs(x(path[t])-x(path[s]))!=2||Math.abs(y(path[t])-y(path[s]))!=2)return false;
    if(!Arrays.equals(turn,t-208,s,turn,s,t))return false;
    shift=path[t]-path[s];
    for(int i=s;i<t;i++)flip[path[i]]^=1;
    boolean ok=true;
    outer:for(int i=s;i<t;i++)for(int q=path[i];r(q)<=bound;q+=shift)if((grid[q]^flip[q])!=grid[q+shift]){ok=false;break outer;}
    for(int i=s;i<t;i++)flip[path[i]]^=1;
    return ok;
 }
 int walk(int i,int p,int d,int limit){
   int from=i;path[i]=p;
   while(i<limit){
      if(r(p)>1018)break;
      bound=Math.max(bound,r(p));
      int b=grid[p];grid[p]^=1;turn[i]=(byte)b;
      d=(d+1-2*b)&3;
      p+=D[d];path[++i]=p;
      if((i&255)==0 && i-from>=256 && certificate(i)){
        tail=i;cost+=i-from;
        int onset=i-104;
        while(onset>0&&turn[onset-1]==turn[onset+103])onset--;
        return onset;
      }
   }
   tail=i;cost+=i-from;unknown++;return -1;
 }
 void init(Start a){
    Arrays.fill(grid,(byte)0);Arrays.fill(seen,(byte)0);
    for(int p:a.z){if(grid[p]!=0)throw new Error();grid[p]=seen[p]=1;}
    bound=a.radius();
 }
 List<Start> extend(Start a,int R,int maxTrials,int keep,int floor){
    init(a);
    int p=O,d=0,j=0;
    List<Integer> times=new ArrayList<>();
    int max=a.t+104*(R+5);
    int[] base=new int[max],head=new int[max];
    for(;j<max;j++){
        if(r(p)>1018)break;
        if(r(p)<=R&&seen[p]==0){times.add(j);seen[p]=1;}
        path[j]=base[j]=p;head[j]=d;turn[j]=grid[p];grid[p]^=1;
        d=(d+1-2*turn[j])&3;p+=D[d];
        bound=Math.max(bound,r(p));
    }
    List<Start> pool=new ArrayList<>();
    int old=bound,n=0;
    for(int k=times.size()-1;k>=0&&n<maxTrials;k--){
        int i=times.get(k);if(i<floor)break;
        while(j>i)grid[base[--j]]^=1;
        p=base[i];if(grid[p]!=0)throw new Error("not fresh");
        grid[p]=1;bound=old;
        int t=walk(i,p,head[i],Math.min(N,i+1800000));
        for(int h=tail-1;h>=i;h--)grid[path[h]]^=1;
        grid[p]=0;n++;attempt++;
        if(t>=0&&(pool.size()<keep||pool.get(pool.size()-1).t<t)){
            int[] z=Arrays.copyOf(a.z,a.z.length+1);z[z.length-1]=p;
            pool.add(new Start(t,z));pool.sort(Comparator.comparingInt(Start::t).reversed());
            if(pool.size()>keep)pool.remove(keep);
        }
    }
    return pool;
 }
 void verify(Start a){
    init(a);int t=walk(0,O,0,N);if(t!=a.t)throw new Error(a+" got "+t);
 }
 void beam(Start a,int R,int width,int trials){
    verify(a);
    List<Start> beam=List.of(a);
    System.out.println("# start "+R+" "+a);
    for(int k=a.z.length+1;k<=9;k++){
        List<Start> pool=new ArrayList<>();
        for(Start q:beam)pool.addAll(extend(q,R,trials,width*2,0));
        pool.sort(Comparator.comparingInt(Start::t).reversed());
        beam=new ArrayList<>();Set<String> seen=new HashSet<>();
        for(Start q:pool){
            int[] z=q.z.clone();Arrays.sort(z);if(!seen.add(Arrays.toString(z)))continue;
            beam.add(q);if(beam.size()==width)break;
        }
        if(beam.isEmpty())break;
        Start win=beam.get(0);verify(win);
        System.out.println(k+" "+R+" "+win);
    }
    System.out.println("# trials "+attempt+" steps "+cost+" unknown "+unknown);
 }
 public static void main(String[] args)throws Exception{
    High h=new High();
    List<String> f=Files.readAllLines(Path.of("seeds.txt"));
    for(int i=2;i<args.length;i++){
        String[] a=args[i].split(":");
        h.beam(Start.read(f.get(Integer.parseInt(a[0]))),Integer.parseInt(a[1]),Integer.parseInt(args[0]),Integer.parseInt(args[1]));
    }
 }
}

