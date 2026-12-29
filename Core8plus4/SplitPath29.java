import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

// Every off-core mark must be read by t=200 inclusive, or be one of
// the 15 special sites. Enumeration in order of first reads, then
// lexicographically for the remaining late marks.
public class SplitPath29 {
 static final int W=512, C=256*513;
 static final int[] v={W,1,-W,-1}, core=Arrays.copyOf(SplitBox29.CELLS,9), extras=Arrays.copyOf(SplitBox29.opts,15);
 static final BitSet known=new BitSet(W*W), fixed=new BitSet(W*W);
 static {for(int z:SplitBox29.opts)known.set(z);for(int z:core)fixed.set(z);}
 static int last;
 static final AtomicLong progress=new AtomicLong();
 static class Task {
  SplitBox29.Runner r=new SplitBox29.Runner();
  int[] a=new int[12]; byte[] color=new byte[W*W];
  int[] read=new int[W*W]; int[] trace=new int[2048];
  long[] counts=new long[5],overlap=new long[5];
  int best=-1,open;String slow=""; long n;int job;
  void check(int k){
   counts[k]++;
   if(known.get(a[8])&&known.get(a[9])&&known.get(a[10])&&known.get(a[11])){overlap[k]++;return;}
   int t=r.run(a,12);n++;
   if(t<0){open++;System.out.println("OPEN "+t+" "+SplitBox29.show(a));}
   if(t>best){best=t;slow=SplitBox29.show(a);}
  }
  void late(int k,int b,int start){
   if(b==4){check(k);return;}
   for(int i=start;i<=extras.length-(4-b);i++)if(read[extras[i]]==0){
     a[8+b]=extras[i];late(k,b+1,i+1);
   }
  }
  void dfs(int p,int d,int t,int k){
    int from=t;
    for(;t<=last;t++){
      trace[t]=p;
      if(read[p]==0&&!fixed.get(p)&&(k>0||t%12==job)){
        a[8+k]=p;
        if(k==3)check(4);
        else{
          read[p]++;
          int left=(d+3)&3;
          dfs(p+v[left],left,t+1,k+1);
          read[p]--;
        }
      }
      read[p]++;
      d=(d+1-2*color[p])&3;color[p]^=1;p+=v[d];
    }
    if(k>0||job==0)late(k,k,0);
    while(t>from){int z=trace[--t];read[z]--;color[z]^=1;}
  }
  void work(int omit,int route){
    job=route;
    int u=0;
    for(int i=0;i<9;i++)if(i!=omit){a[u++]=core[i];color[core[i]]=1;}
    long start=n;dfs(C,0,0,0);
    for(int z:core)color[z]=0;
    if(!Arrays.equals(color,new byte[W*W])||!Arrays.equals(read,new int[W*W]))throw new Error();
    long j=progress.addAndGet(n-start);
    if(j/2000000>(j-n+start)/2000000)System.out.println("extra "+j);
  }
 }
 public static void main(String[] args)throws Exception{
   int nt=Integer.parseInt(args[0]);last=Integer.parseInt(args[1]);if(last>240)throw new Error();
   var jobs=new AtomicInteger();var fs=new ArrayList<Future<Task>>();
   try(var pool=Executors.newFixedThreadPool(nt)){
    for(int w=0;w<nt;w++)fs.add(pool.submit(()->{Task a=new Task();int j;
     while((j=jobs.getAndIncrement())<108)a.work(j%9,j/9);
     return a;}));
   }
   long[] cnt=new long[5],same=new long[5];int max=-1,open=0;String slow="";
   for(var f:fs){Task a=f.get();for(int i=0;i<5;i++){cnt[i]+=a.counts[i];same[i]+=a.overlap[i];}
    open+=a.open;if(a.best>max){max=a.best;slow=a.slow;}}
   System.out.println("last="+last+" counts "+Arrays.toString(cnt)+" overlap "+Arrays.toString(same)+" new "+progress.get()+" open="+open+" max="+max+" "+slow);
 }
}
