import java.util.*;
public class Unique {
 static final int W=1024,C=512*W+512;
 static final int[] delta={1,W,-1,-W};
 static final int[][] cells={{-2,1},{2,7},{3,4},{4,4},{4,7},{5,5},{5,8},{3,14},{4,11},{7,11},{6,11},{5,10},{5,14}};
 static int[] first={3282,1648,3246};
 static byte[] known=new byte[W*W];
 static long nodes; static int total,matches;
 static int min=999,caseNo;
 // post colour 0 unconstrained, 1 white, -1 black. Orientations E,N,W,S.
 static void backward(int p,int d,int steps,int black){
    if(++nodes>500000000L)throw new AssertionError("node limit");
    if(black<min)min=black;
    if(black<=9){System.out.println("match "+black+" at "+steps+" "+(p==C && d==1));if(black!=9 || p!=C || d!=1 || steps!=total-400)throw new AssertionError("unexpected");for(int i=0;i<13;i++)if(i<7||(i-7)/2==caseNo)if(known[C+cells[i][0]+W*cells[i][1]]!=-1)throw new AssertionError("wrong cells");matches++;}
    if(steps==0||black>steps+9)return;
    int q=p-delta[d];
    if(Math.abs(q%W-512)>510||Math.abs(q/W-512)>510)throw new AssertionError("edge");
    byte post=known[q];
    if(post!=1){
        known[q]=1;
        backward(q,(d+1)%4,steps-1,black+(post==-1?-1:0));
    }
    if(post!=-1){
        known[q]=-1;
        backward(q,(d+3)%4,steps-1,black+1);
    }
    known[q]=post;
 }
 public static void main(String[] args){
    int cut=Integer.parseInt(args[0]),depth=Integer.parseInt(args[1]);
    for(int seed=0;seed<3;seed++){
        int end=Integer.parseInt(args[2]); if(end==0)end=first[seed];
        if(end<=cut)throw new AssertionError();
        Arrays.fill(known,(byte)0);
        Set<Integer> b=new HashSet<>();
        for(int i=0;i<13;i++)if(i<7||(i-7)/2==seed)b.add(C+cells[i][0]+W*cells[i][1]);
        int p=C,d=1,start=0,heading=0,count=0;
        for(int t=0;t<end;t++){
            if(t==cut){start=p;heading=d;}
            if(Math.abs(p%W-512)>510||Math.abs(p/W-512)>510)throw new AssertionError();
            boolean left=b.remove(p);
            if(t>=cut&&known[p]==0){known[p]=(byte)(left?-1:1);if(left)count++;}
            if(!left)b.add(p);
            d=(d+(left?1:3))%4;p+=delta[d];
        }
        nodes=0;min=999;caseNo=seed;total=depth;matches=0;
        backward(start,heading,depth,count);
        if(matches!=1)throw new AssertionError();System.out.println(seed+" cut "+cut+" depth "+depth+" end "+end+" nodes "+nodes+" minimum "+min);
    }
 }
}


