import java.util.*;
import java.nio.file.*;
class Strict {
 static boolean[][] a=new boolean[64][8192];
 static int r; static final int target=640,depth=64;
 static long calls;
 
 static boolean walk(int u,int w,int d,int t,int record){
   calls++;
   if(u==record){
     if(t*64>=target*u)return false;
     if(u==depth)return true;
     record++;
   }
   if((t+record-u)*64>=target*record)return false;
   int i=(r+u)&63;
   boolean b=a[i][w];
   a[i][w]=!b;
   int e=(d+(b?3:1))&3;
   boolean ok=false;
   if(u==0 && (e==1||e==2)){
      for(int j=0;(t+2+j+record)*64<target*record;j+=2){
        if(walk(0,w+(e==1?2:-2)+j,(e==1?0:3),t+2+j,record)||(j>0&&walk(0,w+(e==1?2:-2)-j,(e==1?0:3),t+2+j,record))){ok=true;break;}
      }
   }else ok=walk(u+(e==0||e==3?1:-1),w+(e<2?1:-1),e,t+1,record);
   a[i][w]=b;
   return ok;
 }
 
 public static void main(String[] args)throws Exception{
   // Positive control. Black on even levels, white on odd levels
   // sends the ant directly forward, alternating west and north.
   for(int i=0;i<64;i+=2) a[i][4096]=true;
   if(!walk(0,4096,0,0,1))throw new AssertionError("straight");
   for(int i=0;i<64;i+=2) a[i][4096]=false;
   calls=0;
   try(Scanner s=new Scanner(Path.of("../Motion64/medium.txt"))){
     if(s.nextInt()!=64)throw new AssertionError();
     for(int j=0;j<4984;j++){
       int i=s.nextInt(),w=s.nextInt();
       if(w< -183||w>227||(i-w)%2!=0||a[i][4096+w])throw new AssertionError();
       a[i][4096+w]=true;
     }
     if(s.hasNext())throw new AssertionError();
   }
   int starts=0;
   for(r=0;r<64;r++){
     for(int w=-825;w<=869;w++){
       if((w-r)%2!=0)continue;
       starts++;
       if(walk(0,w+4096,(r%2)*3,0,1))throw new AssertionError(r+" "+w);
     }
     if(r%8==7)System.out.println("completed phase "+r);
   }
   System.out.println("No survivors, starts "+starts+", nodes "+calls);
 }
}
