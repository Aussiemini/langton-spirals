import java.util.*;
public class Back {
 static final int W=512,C=256*513;
 static final int[] V={W,1,-W,-1};
 static int[] path=new int[150001],dir=new int[path.length],last=new int[W*W];
 static byte[] a=new byte[W*W];
 static int[] history=new int[100000],where=new int[100000];
 static long nodes,firsts,stops,cutoffs;
 static int best=999, start,initial,p0,depthLimit,budget,margin;
 static String result="";
 static void record(int p,int d,int n,int depth){
    if(n>=best)return;
    best=n;
    List<String> points=new ArrayList<>();
    for(int q=0;q<a.length;q++)if(a[q]==2){
        int x=q%W-p%W,y=q/W-p/W;
        for(int i=0;i<d;i++){int temp=x;x=-y;y=temp;}
        points.add("("+x+","+y+")");
    }
    if(points.size()!=n)throw new Error();
    result="branch="+start+" depth="+depth+" pose="+Eight.pair(p)+" heading="+d+" "+points;
    if(best<=8)System.out.println("CANDIDATE "+best+" "+result);
 }
 // 0 unknown, 1 constrained white, 2 constrained black.
 static void dfs(int p,int d,int n,int depth,int free){
    int base=depth;
    while(true){
        nodes++;
        if(n<best)record(p,d,n,depth);
        if(n>initial+margin||depth>=depthLimit||n-8>depthLimit-depth){cutoffs++;break;}
        p-=V[d];
        if(p<W||p>=W*(W-1)||p%W==0||p%W==W-1){stops++;break;}
        int old=a[p];
        if(old==0 && free>0){
            a[p]=2;
            dfs(p,(d+1)&3,n+1,depth+1,free-1);
            a[p]=0;
        }
        where[depth]=p;history[depth++]=old;
        boolean prevBlack=old==1;
        a[p]=(byte)(prevBlack?2:1);
        d=(d+(prevBlack?1:3))&3;
        n+=prevBlack?1:old==2?-1:0;
    }
    while(depth>base){depth--;a[where[depth]]=(byte)history[depth];}
 }
 static void search(int seed,int cut){
    Arrays.fill(last,-1);Arrays.fill(a,(byte)0);
    int n=0,p=C,d=0;
    for(int i=0;i<13;i++)if((seed&(1<<i))!=0)a[Eight.CELLS[i]]=2;
    for(int t=0;t<150000;t++){
        path[t]=p;dir[t]=d;last[p]=t;
        boolean black=a[p]==2;
        a[p]=(byte)(black?1:2);
        d=(d+(black?3:1))&3;p+=V[d];
    }
    Arrays.fill(a,(byte)0);
    for(int t=149999;t>=cut;t--){
        p=path[t];int e=t==149999?d:dir[t+1];
        boolean b=((e-dir[t])&3)==3;
        if(a[p]==2)n--;
        a[p]=(byte)(b?2:1);if(b)n++;
    }
    best=999;nodes=firsts=cutoffs=stops=0;
    for(int t=cut-1;t>=0;t--){
        p=path[t];int e=dir[t+1];boolean b=((e-dir[t])&3)==3;
        if(a[p]==0){
            if(last[p]!=t)throw new Error();
            start=t;initial=n;firsts++;
            a[p]=(byte)(b?1:2);
            dfs(p,(e+(b?3:1))&3,n+(b?0:1),1,budget);
            a[p]=0;
        }
        if(a[p]==2)n--;
        a[p]=(byte)(b?2:1);if(b)n++;
    }
    if(n!=9)throw new Error();
    System.out.println(seed+" branches="+firsts+" nodes="+nodes+" edges="+stops+" min="+best+" "+result);
    best=999;initial=n;start=-1;nodes=0;
    dfs(C,0,n,0,budget);
    System.out.println("past origin nodes="+nodes+" best="+best+" "+result);
 }
 public static void main(String[] args){
    depthLimit=Integer.parseInt(args[0]);budget=Integer.parseInt(args[1]);margin=Integer.parseInt(args[2]);
    int[] cuts={10091,10031,10023};
    for(int i=0;i<3;i++)search(Eight.SEEDS[i],cuts[i]);
 }
}
