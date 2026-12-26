import java.util.*;
import java.nio.file.*;
public class MinSteps {
    static final int M=256,C=116,INF=100000000;
    int span,cut,left;
    boolean[][] color=new boolean[64][1024];
    int[] costs;
    MinSteps(int k,int h)throws Exception{
        if(h>48||h<=k||k%2!=0||k<2)throw new IllegalArgumentException();
        span=k;cut=h;
        for(String line:Files.readAllLines(Path.of("medium.txt")).subList(1,4985)){
            String[] pair=line.split(" ");
            color[Integer.parseInt(pair[0])][512+Integer.parseInt(pair[1])]=true;
        }
    }
    static int cap(int j){return Math.max(0,Math.min(M-1,j));}
    // At each record u, w=2*(j-C)-(u mod 2), arriving with positive longitudinal velocity.
    // Search up to cut moves. Replace every excursion below left by an optimistic jump.
    void search(int u,int w,int sign,int time){
        if(time>=cut)return;
        if(u==left+span){
            int j=cap((w+(u&1))/2+C);
            costs[j]=Math.min(costs[j],time);
            return;
        }
        int row=u&63,col=w+512;
        boolean black=color[row][col];
        color[row][col]=!black;
        int vertical=1-2*(u&1);
        int dx=black?vertical*sign:-vertical*sign;
        int dw=-vertical*dx;
        if(u==left && dx<0){
            // First and last transverse increments equal vertical.
            // Their sum is 2*vertical, remaining steps can change w by at most one each.
            for(int len=2;time+len+span<cut;len+=2){
                if(len==2)search(left,w+2*vertical,1,time+2);
                else {
                    search(left,w+len*vertical,1,time+len);
                    search(left,w+(4-len)*vertical,1,time+len);
                }
            }
        } else search(u+dx,w+dw,dx,time+1);
        color[row][col]=black;
    }
    int[][] matrix(int u){
        int[][] out=new int[M][M];
        left=u;
        for(int j=0;j<M;j++){
            costs=out[j];
            for(int i=0;i<M;i++)costs[i]=Math.max(cut,2*Math.abs(i-j));
            search(u,2*(j-C)-(u&1),1,0);
        }
        // Starts beyond either edge are all white within the horizon.
        // Moving the start farther out can move the clamped end back towards that edge.
        for(int j=M-2;j>=0;j--)out[0][j]=Math.min(out[0][j],out[0][j+1]);
        for(int j=1;j<M;j++)out[M-1][j]=Math.min(out[M-1][j],out[M-1][j-1]);
        return out;
    }
    void test(int phase){
        int[][] d=new int[M][M];
        for(int j=0;j<M;j++){Arrays.fill(d[j],INF);d[j][j]=0;}
        int[][][] graph=new int[64/span][][];
        for(int i=0;i<graph.length;i++)graph[i]=matrix(phase+i*span);
        System.out.print(span+" "+cut+" "+phase);
        for(int period=1;period<=4;period++){
            for(int[][] a:graph){
                int[][] next=new int[M][M];
                for(int i=0;i<M;i++){
                    int[] out=next[i];Arrays.fill(out,INF);
                    for(int j=0;j<M;j++){
                        int prev=d[i][j];if(prev>=INF)continue;
                        for(int l=0;l<M;l++)out[l]=Math.min(out[l],prev+a[j][l]);
                    }
                }
                d=next;
            }
            int best=INF;
            for(int i=0;i<M;i++)best=Math.min(best,d[i][i]);
            System.out.print(" "+best);
            if(period==1){
                // Find a potential h with d[i][j] >= best + h[j]-h[i].
                int[] h=new int[M];
                for(int t=0;t<M;t++){
                    boolean changed=false;
                    for(int i=0;i<M;i++)for(int j=0;j<M;j++){
                        int upper=h[i]+d[i][j]-best;
                        if(h[j]>upper){h[j]=upper;changed=true;}
                    }
                    if(!changed)break;
                }
                boolean proved=true;
                for(int i=0;i<M;i++)for(int j=0;j<M;j++)
                    if(h[j]-h[i]>d[i][j]-best)proved=false;
                System.out.print(proved?" all":" bounded");
            }
        }
        System.out.println();
    }
    public static void main(String[] args)throws Exception{
        int k=Integer.parseInt(args[0]),cut=Integer.parseInt(args[1]);
        MinSteps model=new MinSteps(k,cut);
        if(args.length==3)model.test(Integer.parseInt(args[2]));else for(int i=0;i<k;i++)model.test(i);
    }
}
