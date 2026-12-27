public class Fewer {
 public static void main(String[] args){
  Cover.Runner r=new Cover.Runner();int n=0,max=0,open=0;
  for(int m=0;m<8192;m++){
   int k=Integer.bitCount(m);
   if(k==10||k==11){int t=r.run(m,-1,-1);if(t<0)throw new Error();max=Math.max(max,t);n++;}
   if(k==10)for(int x=-10;x<=10;x++) outer:for(int y=-10;y<=10;y++){
    int p=Cover.pos(x,y);for(int w:Cover.CELLS)if(w==p)continue outer;
    int t=r.run(m,p,-1);if(t<0){if(m!=1023||x!=0||y!=6)throw new Error();open++;}max=Math.max(max,t);n++;
   }
  }
  if(open!=1)throw new Error();
  System.out.println(n+" smaller starts, "+open+" spiral candidate, latest highway "+max);
 }
}
