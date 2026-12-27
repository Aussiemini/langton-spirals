import java.util.*;
public class Replay {
 public static void main(String[] args){
  int[] steps={1,2048,-1,-2048};
  int C=1024*2049;
  int[][] extras={{0,6},{-9,6},{-7,-9},{-5,-8},{-5,2},{-4,10},{-3,3},{-2,9},{0,-9},{3,1},{5,-4},{9,-2},{10,-2},{10,8}};
  for(int[] e:extras){
   BitSet cells=new BitSet(),seen=new BitSet();
   for(int[] z:new int[][]{{-3,-2},{-4,-2},{-5,-1},{-3,1},{-9,-6},{-8,-7},{-7,-8},{-6,-7},{-6,-6},{4,1},{0,6},e})cells.set(C+z[0]+2048*z[1]);
   int p=C,d=1;
   for(int i=0;i<6000000;i++){
    if(p%2048<1||p%2048>=2047||p/2048<1||p/2048>=2047)throw new Error();
    seen.set(p);d=(d+(cells.get(p)?1:3))%4;cells.flip(p);p+=steps[d];
   }
   for(int x=-400;x<=400;x++)for(int y=-400;y<=400;y++)if(seen.get(C+x+2048*y)==((x==-3&&y==3)||(x==-2&&y==9)))throw new Error();
  }
  System.out.println("14 independent finite replays OK, 6 million steps each, 801 x 801.");
 }
}
