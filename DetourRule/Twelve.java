import java.util.*;
class Twelve {
 static int p(int x,int y){return LineRunner30.pos(x,y);}
 public static void main(String[] args){
  var r=new LineRunner30.Runner();
  Set<String> seen=new HashSet<>();int open=0;
  for(int base=0;base<2;base++)for(int flag=0;flag<2;flag++){
   int[] a=Arrays.copyOf(LineRunner30.CELLS,17);
   a[9]=flag==0?p(9,-2):p(7,-6);
   if(base==1){a[10]=p(-3,9);a[11]=p(-1,10);a[12]=p(-2,10);}
   a[13]=p(-6,10);a[14]=p(-6,11);a[15]=p(-5,10);a[16]=p(-5,11);
   int[] b=new int[12];
   for(int m=0;m<1<<17;m++)if(Integer.bitCount(m)==12){
    int k=0;for(int i=0;i<17;i++)if((m>>i&1)>0)b[k++]=a[i];
    Arrays.sort(b);
    if(!seen.add(Arrays.toString(b)))continue;
    if(r.run(b,12)<0){open++;System.out.println("open "+Arrays.toString(b));}
   }
  }
  System.out.println("distinct "+seen.size()+" without highway certificate "+open);
 }
}
