import java.util.*;
import java.io.*;
class Proof678{ static final int[] DIR={1024,1,-1024,-1}; static String show(int[] a){return Arrays.stream(a).mapToObj(z->"("+(z%1024-512)+","+(z/1024-512)+")").toList().toString();} int part,parts;
 static int[] read(Scanner sc){int[] v=new int[sc.nextInt()];for(int i=0;i<v.length;i++)v[i]=sc.nextInt();return v;}
 int[] dead,A,order,pre,seed,req;
 int[] s=new int[12],path=new int[10000];byte[] board=new byte[1024*1024];boolean[] target=new boolean[board.length],retired=new boolean[board.length];
 int end,best=-1,backbest=-1,min=9999;long nodes,joins,ok,hits;int[] dist=new int[board.length];
 void assess(int t,int n){
  joins++;
  for(int z:req)if(board[z]<0)return;
  ok++;
  int extra=0,k=0;
  for(;k<order.length;k++){
   int z=order[k];
   if(board[z]>=0){if((board[z]==1)!=target[z])break;}
   else if(target[z]){
    int a=n;while(a<n+extra&&s[a]!=z)a++;
    if(a==n+extra){if(a==12)break;s[a]=z;extra++;}
   }
  }
  if(k<635)return;
  hits++;
  int left=0;while(left<Math.min(t,1716)&&path[t-1-left]==pre[1715-left])left++;
  if(left>0)left--; int errors=0;
  for(int z:A)if(board[z]!=1)errors++;
  int free=0;for(int z:A)if(board[z]<0)free++; errors-=Math.min(free,12-n);
  for(int h=0;h<t;h++){int z=path[h];if(board[z]==1&&!retired[z]&&!target[z]){errors++;board[z]=2;}}
  for(int h=0;h<t;h++)if(board[path[h]]==2)board[path[h]]=1;
  if(k>best||left+k>backbest||errors<min){
   System.out.println("H "+k+" "+left+" "+errors+" "+t+" "+n+" "+show(Arrays.copyOf(s,n+extra)));
  }
  best=Math.max(best,k);backbest=Math.max(backbest,left+k);min=Math.min(min,errors);
 }
 void walk(int t,int n,int p,int d){
  if(t+dist[p]>end)return;
  nodes++;
  if((n>seed.length||part==0)&&p==order[0]&&d==2)assess(t,n);
  if(t>=end)return;
  path[t]=p;byte c=board[p];
  if(c<=0){board[p]=1;int h=(d+1)&3;walk(t+1,n,p+DIR[h],h);}
  if(c==1||c<0&&n<12&&(n>seed.length||t%parts==part)){board[p]=0;int h=(d+3)&3;if(c<0)s[n]=p;walk(t+1,n+(c<0?1:0),p+DIR[h],h);}
  board[p]=c;
 }
 void run(int root,int until)throws Exception{
  if(root<0||root>2||until>2400||until<1500||parts<1)throw new Error();end=until;Arrays.fill(board,(byte)-1);
  try(Scanner sc=new Scanner(new File("ref635.txt"))){dead=read(sc);A=read(sc);read(sc);order=read(sc);}
  try(Scanner sc=new Scanner(new File("prefix.in"))){for(int i=0;i<4;i++){int[] r=read(sc);if(root==i)seed=r;}pre=read(sc);}
  for(int z:A)target[z]=true;for(int z:dead)retired[z]=true;
  for(int z=0;z<dist.length;z++)dist[z]=2*Math.max(Math.abs((z%1024-512)+4),Math.abs((z/1024-512)+10))-1;
  int p=524800,d=0,n=0;
  for(int z:seed){board[z]=1;s[n++]=z;}
  for(int t=0;t<1500;t++){
   path[t]=p;boolean c=board[p]==1;board[p]=(byte)(c?0:1);d=(d+(c?3:1))&3;p+=DIR[d];
  }
  if(Math.abs(p%1024-512)>50||Math.abs(p/1024-512)>50)throw new Error();req=Arrays.stream(dead).filter(z->board[z]<0).toArray();
  walk(1500,n,p,d);
  System.out.println("DONE "+part+" "+root+" "+end+" "+nodes+" "+joins+" "+ok+" "+hits+" "+best+" "+backbest+" "+min);
 }
 public static void main(String[] args)throws Exception{int root=Integer.parseInt(args[0]),until=Integer.parseInt(args[1]),parts=Integer.parseInt(args[2]);try(var ex=java.util.concurrent.Executors.newFixedThreadPool(16)){var fs=new ArrayList<java.util.concurrent.Future<?>>();for(int a=0;a<parts;a++){int b=a;fs.add(ex.submit(()->{var r=new Proof678();r.part=b;r.parts=parts;r.run(root,until);return 0;}));}for(var f:fs)f.get();}}
}



