import java.nio.file.*;
import java.util.*;

public class Records {
    // Relative level 0 is the record at which the clock is reset.
    static final int N=64, OFFSET=2000;
    static boolean[][] cells=new boolean[N][4001];
    static long nodes;
    static int phase, lane, largest, loss;
    static int[] best=new int[N+1];
    static int rate=640;

    static void visit(int h,int y,int incoming,int time,int high) {
        ++nodes;
        if(h>high) {
            if(64*time>=rate*h)return;
            high=h;
            largest=Math.max(largest,h);
            best[h]=Math.min(best[h],time);
            loss=Math.max(loss,rate*h-64*time);
            if(h==N)throw new AssertionError("survivor "+phase+" "+lane);
        }
        // Every continuation must reach the next record before its deadline.
        int last=(rate*(high+1)-1)/64;
        if(time+high+1-h<=last) {
            int row=(phase+h)%N;
            boolean dark=cells[row][y];
            cells[row][y]=!dark;
            int parity=(row%2==0?1:-1);
            int forward=(dark?1:-1)*incoming*parity;
            int side=-parity*forward;
            if(h==0 && forward<0) {
                int budget=last-time-(high+1);
                // First and last steps of the excursion both move sideways by parity.
                for(int shift=2*parity-((budget-2) & ~1);shift<=2*parity+budget-2;shift+=2) {
                    int cost=2+Math.abs(shift-2*parity);
                    visit(0,y+shift,1,time+cost,high);
                }
            } else {
                visit(h+forward,y+side,forward,time+1,high);
            }
            cells[row][y]=dark;
            return;
        }
    }
    public static void main(String[] args)throws Exception {
        if(args.length>0)rate=Integer.parseInt(args[0]);
        if(rate<64||rate>768)throw new IllegalArgumentException();
        Arrays.fill(best,Integer.MAX_VALUE);
        try(Scanner in=new Scanner(Path.of("../Motion64/medium.txt"))) {
            if(in.nextInt()!=64)throw new AssertionError();
            for(int i=0;i<4984;i++) {
                int r=in.nextInt(),w=in.nextInt();
                if(w< -183||w>227||(r-w)%2!=0||cells[r][OFFSET+w])throw new AssertionError();
                cells[r][OFFSET+w]=true;
            }
            if(in.hasNext())throw new AssertionError();
        }
        // The two extra lanes at
        // either end represent both parities on all-white neighbourhoods.
        int starts=0;
        for(lane=-185-rate;lane<=229+rate;lane++){
            for(phase=lane&1;phase<N;phase+=2) {
                visit(0,OFFSET+lane,1,0,0);
                starts++;
            }
            if(lane%200==0)System.out.println(lane+" "+nodes+" "+largest);
        }
        System.out.println("rate "+rate+" starts "+starts+" nodes "+nodes+
            " greatest surviving distance "+largest+" max deficit /64 "+loss);
        System.out.println(Arrays.toString(Arrays.copyOfRange(best,1,largest+1)));
    }
}
