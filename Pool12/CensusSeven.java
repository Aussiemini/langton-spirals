import java.util.*;
import java.util.concurrent.*;
class CensusSeven {
 public static void main(String[] args)throws Exception{
  var set=new TreeSet<Integer>();var common=new TreeSet<Integer>();
  try(var sc=new Scanner(new java.io.File("pop.in"))){for(int h=0;h<30;h++){
   var row=new TreeSet<Integer>();for(int i=0;i<12;i++)row.add(PoolRunner.pos(sc.nextInt(),sc.nextInt()));
   if(row.size()!=12)throw new Error();if(h==0)common.addAll(row);else common.retainAll(row);set.addAll(row);
  }}
  set.removeAll(common);if(common.size()!=8||set.size()!=60)throw new Error();
  int key=PoolRunner.pos(-17,-1);if(!set.remove(key))throw new Error();int[] p=set.stream().mapToInt(x->x).toArray();
  try(var ex=Executors.newFixedThreadPool(6)){
   var fs=new ArrayList<Future<?>>();for(int i=0;i<6;i++){int id=i;fs.add(ex.submit(()->{
    var r=new PoolRunner.Runner();int[] s=Arrays.copyOf(common.stream().mapToInt(x->x).toArray(),12);
    int[] shifts=new int[4];int max=-1,open=0,count=0;String best="";
    for(int omit=0;omit<8;omit++){
     int saved=s[omit];s[omit]=key;
     for(int h=0;h<59;h++)for(int j=h+1;j<59;j++)for(int k=j+1;k<59;k++)for(int l=k+1+id;l<59;l+=6){
     s[8]=p[h];s[9]=p[j];s[10]=p[k];s[11]=p[l];int t=r.run(s,12);count++;
     if(t<0){System.out.println("OPEN "+t+" "+PoolRunner.show(s));open++;continue;}
     shifts[(r.vx>0?2:0)+(r.vy>0?1:0)]++;
     if(t>max){max=t;best=PoolRunner.show(s);}
    }
    s[omit]=saved;System.out.println("STEP "+id+" "+omit+" "+count);}
    System.out.println("DONE "+id+" "+count+" "+open+" "+Arrays.toString(shifts)+" "+max+" "+best);
   }));}for(var f:fs)f.get();
  }
 }
}
