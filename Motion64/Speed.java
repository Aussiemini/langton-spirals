import java.util.*;
public class Speed {
    // Each edge skips an even number of fresh longitudinal levels.
    static final int M=MinSteps.M;
    int[][][][] matrix=new int[32][][][];
    int[][] h=new int[32][M];
    int[] widths={6,8,10,12};
    Speed(int extra)throws Exception{
        for(int r=0;r<32;r++){
            matrix[r]=new int[widths.length][][];
            for(int k=0;k<widths.length;k++){
                int D=widths[k];
                matrix[r][k]=new MinSteps(D,D+extra).matrix(2*r);
            }
        }
    }
    int value(int r,int j,int target){
        int best=Integer.MIN_VALUE;
        for(int k=0;k<widths.length;k++){
            int[] price=matrix[r][k][j],next=h[(r+widths[k]/2)%32];
            int lowest=Integer.MAX_VALUE;
            for(int i=0;i<M;i++)lowest=Math.min(lowest,64*price[i]+next[i]);
            best=Math.max(best,lowest-widths[k]*target);
        }
        return best;
    }
    boolean certify(int target){
        for(int[] a:h)Arrays.fill(a,0);
        for(int round=0;round<80;round++){
            boolean ok=true;
            for(int r=31;r>=0;r--)for(int j=0;j<M;j++){
                int p=value(r,j,target);
                if(p<h[r][j]){h[r][j]=p;ok=false;}
            }
            if(ok){
                for(int r=0;r<32;r++)for(int j=0;j<M;j++)
                    if(h[r][j]>value(r,j,target))throw new Error();
                return true;
            }
        }
        return false;
    }
    void save(int target,int extra)throws Exception{
        try(java.io.PrintWriter out=new java.io.PrintWriter("witness"+target+".txt")){
            out.println(target+" "+extra);
            for(int r=0;r<32;r++)for(int j=0;j<M;j++){
                for(int k=0;k<widths.length;k++){
                    int[] price=matrix[r][k][j],next=h[(r+widths[k]/2)%32];
                    int i=0;
                    while(i<M && 64*price[i]+next[i]>=widths[k]*target+h[r][j])i++;
                    if(i==M){out.println(h[r][j]+" "+widths[k]);break;}
                }
            }
        }
    }
    public static void main(String[] args)throws Exception{
        Speed s=new Speed(Integer.parseInt(args[0]));
        for(int i=1;i<args.length;i++){
            int target=Integer.parseInt(args[i]);
            boolean ok=s.certify(target);System.out.println(target+" "+ok);if(ok)s.save(target,Integer.parseInt(args[0]));
        }
    }
}

