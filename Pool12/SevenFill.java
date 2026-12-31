import java.util.*;
import java.util.concurrent.*;
class SevenFill {
 static final int[][] groups=new int[3][];
 static class Worker implements Runnable {
  int[] s=new int[12]; long count,open;int max=-1;String witness;
  long[] shifts=new long[4];PoolRunner.Runner r=new PoolRunner.Runner();
  int[] core;
  Worker(int[] c){core=c;}
  void choose(int depth,int begin){
   if(depth==12){
    int t=r.run(s,12);count++;
    if(t<0){open++;System.out.println("OPEN "+t+" "+PoolRunner.show(s));return;}
    shifts[(r.vx>0?2:0)+(r.vy>0?1:0)]++;
    if(t>max){max=t;witness=PoolRunner.show(s);}return;
   }
   for(int i=begin;i<groups[1].length;i++){s[depth]=groups[1][i];choose(depth+1,i+1);}
   if(depth==11)for(int q:groups[2]){s[depth]=q;choose(12,0);}
  }
  public void run(){
   int j=0;for(int i=0;i<8;i++)if((core[0]&(1<<i))!=0)s[j++]=groups[0][i];
   choose(7,0);
   System.out.println("DONE "+core[0]+" "+count+" "+open+" "+Arrays.toString(shifts)+" "+max+" "+witness);
  }
 }
 public static void main(String[] args)throws Exception{
  var freq=new TreeMap<Integer,Integer>();
  try(var sc=new Scanner(new java.io.File("pop.in"))){
   for(int i=0;i<30;i++){
    var row=new HashSet<Integer>();for(int j=0;j<12;j++)row.add(PoolRunner.pos(sc.nextInt(),sc.nextInt()));
    if(row.size()!=12)throw new Error();for(int z:row)freq.merge(z,1,Integer::sum);
   }
  }
  for(int k=0;k<3;k++){int g=k;groups[k]=freq.keySet().stream().filter(z->(freq.get(z)==30?0:freq.get(z)==1?2:1)==g).mapToInt(x->x).toArray();}
  if(groups[0].length!=8||groups[1].length!=14||groups[2].length!=46)throw new Error();
  groups[1]=Arrays.stream(groups[1]).filter(z->z!=PoolRunner.pos(-17,-1)).toArray(); if(groups[1].length!=13)throw new Error();
  try(var ex=Executors.newFixedThreadPool(6)){
   var fs=new ArrayList<Future<?>>();for(int mask=0;mask<256;mask++)if(Integer.bitCount(mask)==7){
    int m=mask;fs.add(ex.submit(()->new Worker(new int[]{m}).run()));
   }for(var f:fs)f.get();
  }
 }
}
