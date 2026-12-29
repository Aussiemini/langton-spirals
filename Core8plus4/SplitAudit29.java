import java.util.*;
import java.util.concurrent.*;

// Second implementation. Undo each forward move literally.
// The check compares boards at consecutive periods on all future reads.
public class SplitAudit29 {
 static final int W=768, O=384*(W+1), N=W*W;
 static final int[] D={W,1,-W,-1}, J={949,324,949,949,373};
 static final int[][] sets={
   {-3,9,9,-2,-1,14,-1,15},
   {4,1,-4,8,2,9,-2,8},
   {-3,9,9,-2,2,14,1,15},
   {-3,9,9,-2,1,14,-3,14},
   {-3,9,9,-2,-1,10,-2,10}
 };
 static final int[] core={-3,-2,-4,-2,-5,-1,-3,1,-9,-6,-8,-7,-7,-8,-6,-7,-6,-6};
 static void need(boolean b){if(!b)throw new AssertionError();}
 static void put(boolean[] a,int[] xy){
  for(int i=0;i<xy.length;i+=2){int z=O+xy[i]+W*xy[i+1];need(!a[z]);a[z]=true;}
 }
 static boolean inside(int p){return p>W&&p<N-W&&p%W!=0&&p%W!=W-1;}
 boolean[] board=new boolean[N],odd=new boolean[N];
 int[] path=new int[500000];
 boolean permanent(int t,int p,int h,int oldP,int oldH,int gain){
   if(h!=oldH||gain!=12)return false;
   int dx=p%W-oldP%W,dy=p/W-oldP/W;
   if(Math.abs(dx)!=2||Math.abs(dy)!=2)return false;
   for(int i=t-104;i<t;i++)odd[path[i]]^=true;
   boolean ok=true;
   out:for(int i=t-104;i<t;i++){
     int x=path[i]%W,y=path[i]/W;
     while(0<=x&&x<W&&0<=y&&y<W){
       int z=y*W+x;x+=dx;y+=dy;
       boolean next=x>=0&&x<W&&y>=0&&y<W&&board[y*W+x];
       if((board[z]^odd[z])!=next){ok=false;break out;}
     }
   }
   for(int i=t-104;i<t;i++)odd[path[i]]^=true;
   return ok;
 }
 long test(int id,int piece){
   put(board,core);put(board,sets[id]);
   int p=O,h=0,black=13;
   BitSet free=new BitSet(N);
   for(int i=0;i<J[id];i++){
     need(inside(p)); free.set(p);
     int rot=board[p]?-1:1;black+=rot;board[p]^=true;h=(h+rot)&3;p+=D[h];
   }
   int joinP=p,joinH=h;
   boolean[] copy=board.clone();
   for(int i=J[id];i<50000;i++){
    need(inside(p));free.clear(p);h=(h+(copy[p]?3:1))&3;copy[p]^=true;p+=D[h];
   }
   int[] f=free.stream().toArray();need(f.length==21);
   int hits=0, other=999999;
   for(int i=piece;i<(1<<21);i+=8){
     p=joinP;h=joinH;int n=black;
     for(int j=i;j!=0;j&=j-1){
       int q=f[Integer.numberOfTrailingZeros(j)];n+=board[q]?-1:1;board[q]^=true;
     }
     int t=0;
     while(true){
       int oldP=p,oldH=h,oldN=n;
       for(int j=0;j<104;j++){
        if(n<=13){need(n==13&&i==0&&p==O&&h==0&&t==J[id]);hits++;}
        if(i!=0)other=Math.min(other,n);
        p-=D[h];need(inside(p));path[t++]=p;
        board[p]^=true;
        if(board[p]){n++;h=(h+1)&3;}else{n--;h=(h+3)&3;}
       }
       if(t%416==0&&permanent(t,p,h,oldP,oldH,n-oldN))break;
     }
     need(n>13);
     for(int j=0;j<t;j++)board[path[j]]^=true;
     for(int j=i;j!=0;j&=j-1)board[f[Integer.numberOfTrailingZeros(j)]]^=true;
   }
   need(hits==(piece==0?1:0));return other;
 }
 public static void main(String[] args)throws Exception{
  var list=new ArrayList<Future<Long>>();
  try(var pool=Executors.newFixedThreadPool(12)){
   for(int i=0;i<40;i++){int j=i;list.add(pool.submit(()->new SplitAudit29().test(j%5,j/5)));}
   for(int j=0;j<5;j++){
     long minimum=Long.MAX_VALUE;
     for(int i=j;i<40;i+=5)minimum=Math.min(minimum,list.get(i).get());
     System.out.println("case="+j+" checkpoint="+J[j]+" unique minimum=13 minimum changed="+minimum);
   }
  }
 }
}
