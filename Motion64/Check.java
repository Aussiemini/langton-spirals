import java.util.*;
import java.nio.file.*;
public class Check {
    final int[][] H=new int[32][256], K=new int[32][256];
    final boolean[][] black=new boolean[64][1024];
    int target,slack,r,j,length,limit,phase;
    long branches;
    int minH;
    void require(boolean condition){
        if(!condition)throw new AssertionError("invalid at "+r+" "+j);
    }
    void test(int i,int time){
        require(64L*time+H[phase][i]>=1L*target*length+H[r][j]);
    }
    // Walk in the physical N,E,S,W headings, with r denoting the even level 2r.
    void go(int a,int w,int d,int time){
        if(time+length-a>=limit)return;
        // Even the cheapest possible endpoint is already expensive enough.
        if(64L*(time+length-a)+minH>=1L*target*length+H[r][j])return;
        if(a==length){
            int end=Math.max(0,Math.min(255,116+w/2));
            int low=(j==0?0:end),high=(j==255?255:end);
            for(int i=low;i<=high;i++)test(i,time);
            return;
        }
        branches++;
        boolean[] row=black[(2*r+a)%64];
        int col=w+512;
        int e=(d+(row[col]?3:1))%4;
        row[col]=!row[col];
        int next=a+((e==0||e==3)?1:-1);
        int v=w+(e<2?1:-1);
        if(next<0){
            require(e==1);
            // Relax the excursion. Exit to w+1 and return from b-1.
            for(int b=w-limit;b<=w+limit;b+=2){
                int t=time+2+Math.abs((b-1)-v);
                if(t+length<limit)go(0,b,0,t);
            }
        }else go(next,v,e,time+1);
        row[col]=!row[col];
    }
    void verify(String name)throws Exception{
        try(Scanner sc=new Scanner(Path.of("medium.txt"))){
            require(sc.nextInt()==64);
            for(int i=0;i<4984;i++){
                int x=sc.nextInt(),w=sc.nextInt();
                require(w>=-183&&w<=227&&(x-w)%2==0&&!black[x][512+w]);
                black[x][512+w]=true;
            }
            require(!sc.hasNext());
        }
        try(Scanner sc=new Scanner(Path.of(name))){
            target=sc.nextInt();slack=sc.nextInt();
            require(target==240&&slack==36);
            for(int x=0;x<32;x++)for(int y=0;y<256;y++){
                H[x][y]=sc.nextInt();K[x][y]=sc.nextInt();
                require(H[x][y]>=-2400&&H[x][y]<=0);
                require(K[x][y]>=6&&K[x][y]<=12&&K[x][y]%2==0);
            }
            require(!sc.hasNext());
        }
        for(r=0;r<32;r++)for(j=0;j<256;j++){
            length=K[r][j];limit=slack+length;
            require(length>=2&&length%2==0&&length<=48&&slack<=48&&limit<=48);
            phase=(r+length/2)%32;
            minH=Arrays.stream(H[phase]).min().getAsInt();
            for(int i=0;i<256;i++)test(i,Math.max(limit,2*Math.abs(i-j)));
            go(0,2*j-232,0,0);
        }
        System.out.println("Verified "+target+" steps per 64 using 8192 states and "+branches+" recursive visits");
    }
    public static void main(String[] args)throws Exception{new Check().verify(args[0]);}
}
