import java.nio.file.*;
import java.util.*;
class Replay extends High {
    public static void main(String[] args) throws Exception {
        Replay h = new Replay();
        int count = 0;
        for (String line : Files.readAllLines(Path.of("results.csv")).subList(1,25)) {
            String[] f = line.split(",",9);
            String[] entry = f[8].replace("\"","").split(": ");
            Start a = Start.read(f[3]+" "+entry[1]);
            if (!entry[0].equals(f[0]) || a.z().length != Integer.parseInt(f[0])
                    || a.radius()!=Integer.parseInt(f[5]) || a.radius()>Integer.parseInt(f[1]))
                throw new AssertionError(line);
            h.verify(a);
            if (h.shift != Integer.parseInt(f[6])+W*Integer.parseInt(f[7]))
                throw new AssertionError("shift "+line);
            for (int div:new int[]{8,52})
                if(Arrays.equals(h.turn,h.tail-104,h.tail-div,h.turn,h.tail-104+div,h.tail))
                    throw new AssertionError("period "+line);
            System.out.println(++count+" verified T="+a.t()+" R="+a.radius());
        }
    }
}
