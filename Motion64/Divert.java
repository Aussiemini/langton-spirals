import java.nio.file.*;
import java.util.*;
public class Divert {
    static final int W=1024,U=2048,N=1024*1024;
    static int cell(int u,int w){return (u+U)*W+w+512;}
    static int u(int p){return p/W-U;}
    static int w(int p){return p%W-512;}
    static final int[] STEP={W-1,W+1,-W+1,-W-1};
    byte[] board=new byte[W*U*2], delta=new byte[board.length];
    int[] path=new int[N+1],times=new int[64],head=new int[64];
    long total;
    long[] tests=new long[5], poses=new long[5],hits=new long[5];
    int[] stats=new int[5];
    Divert()throws Exception{
        List<String> lines=Files.readAllLines(Path.of("medium.txt"));
        if(lines.size()!=4985 || !lines.get(0).equals("64")) throw new Error();
        for(String line:lines.subList(1,lines.size())){
            String[] a=line.split(" ");
            int r=Integer.parseInt(a[0]),w=Integer.parseInt(a[1]);
            for(int i=r-U;i<U;i+=64) board[cell(i,w)]=1;
        }
    }
    boolean valid(int start,int end,int D){
        int x=u(path[start]),shift=D*W;
        for(int i=start;i<end;i++) delta[path[i]]^=1;
        boolean ok=true;
        outer:for(int i=start;i<end;i++){
            for(int p=path[i];u(p)<x;p+=shift){
                if((board[p]^delta[p])!=board[p+shift]){ok=false;break outer;}
            }
        }
        for(int i=start;i<end;i++) delta[path[i]]^=1;
        return ok;
    }
    void run(int u0,int w0,int d,int limit,int[] mods,int id){
        for(int p:mods)board[p]^=1;
        int p=cell(u0,w0),origin=d,next=512,index=0,t=0,reason=0;
        int found=0;
        while(t<limit){
            path[t]=p;
            if(u(p)==next){
                times[index]=t;head[index]=d;
                for(int j=1;j<=Math.min(4,index);j++){
                    int s=times[index-j];
                    tests[j]++;
                    if(path[s]+64*j*W!=p||head[index-j]!=d)continue;
                    poses[j]++;
                    if(!valid(s,t,64*j))continue;
                    int lo=500,hi=-500;
                    for(int i=s;i<t;i++){lo=Math.min(lo,w(path[i]));hi=Math.max(hi,w(path[i]));}
                    if(hi<80||lo>170)continue;
                    if((found&(1<<j))==0){
                        System.out.println("hit "+id+" "+u0+" "+w0+" "+origin+" "+(64*j)+" "+s+" "+(t-s)+" "+lo+" "+hi+" "+Arrays.toString(mods));
                        hits[j]++;found|=1<<j;
                    }
                }
                index++;next+=64;
            }
            if(Math.abs(w(p))>384){reason=1;break;}
            if(Math.abs(u(p))>=1920){reason=2;break;}
            int b=board[p];board[p]^=1;d=(d+1-2*b)&3;
            p+=STEP[d];t++;
        }
        total+=t;stats[found!=0?3:reason]++;
        while(t>0)board[path[--t]]^=1;
        for(int z:mods)board[z]^=1;
    }
    void report(int n){
        System.out.println(n+" steps="+total+" outcomes="+Arrays.toString(stats)+" tests="+Arrays.toString(tests)+" poses="+Arrays.toString(poses)+" hits="+Arrays.toString(hits));
    }
    public static void main(String[] args)throws Exception{
        Divert a=new Divert();
        int n=0;
        for(int x=-U;x<384;x++)Arrays.fill(a.board,cell(x,-512),cell(x,-512)+W,(byte)0);
        for(String l:Files.readAllLines(Path.of("entry.txt"))){
            String[] f=l.split(" ");
            a.board[cell(Integer.parseInt(f[0]),Integer.parseInt(f[1]))]=1;
        }
        for(String line:Files.readAllLines(Path.of("marks.txt"))){
            String[] f=line.split(" ");
            int u=Integer.parseInt(f[1]),w=Integer.parseInt(f[2]);
            a.run(280,172,1,N,new int[]{cell(u,w)},Integer.parseInt(f[0]));
            if(++n%1000==0)a.report(n);
        }
        a.report(n);
    }
}

