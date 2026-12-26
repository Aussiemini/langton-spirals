import java.util.*;
import java.nio.file.*;
public class Late extends High {
 public static void main(String[] args)throws Exception{
  Late h=new Late();
  for(String file:args) for(String line:Files.readAllLines(Path.of(file)))if(line.startsWith("9 200 ")){
    var z=Start.read(line.substring(6)).z();
    for(int count:new int[]{8,7}){
      int[] cut=Arrays.copyOf(z,count);
      Start s=new Start(0,cut);h.init(s);
      int t=h.walk(0,O,0,N);
      if(t<0)continue;
      s=new Start(t,cut);System.out.println("# "+s);
      List<Start> best=h.extend(s,200,2400,12,t-175000);
      if(best.isEmpty())continue;
      h.verify(best.get(0));
      System.out.println((count+1)+" 200 "+best.get(0));
      if(count==7)for(Start b:best){
          var win=h.extend(b,200,500,1,b.t()-65000);
          if(!win.isEmpty()&&win.get(0).t()>2400000){h.verify(win.get(0));System.out.println("9 200 "+win.get(0));}
      }
    }
  }
 }
}
