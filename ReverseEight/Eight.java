/* Coordinate helpers for Back.java. */
import java.util.*;
import java.util.concurrent.*;

public final class Eight {
    static final int W=512, M=W/2, CENTER=M*W+M, LIMIT=300_000;
    static final int[] DIRECTIONS={W,1,-W,-1};
    static final int[] CELLS={pos(-2,1),pos(2,7),pos(3,4),pos(4,4),
        pos(4,7),pos(5,5),pos(5,8),pos(3,14),pos(4,11),
        pos(7,11),pos(6,11),pos(5,10),pos(5,14)};
    static final int[] SEEDS={127|(3<<7),127|(3<<9),127|(3<<11)};
    static int pos(int x,int y) {return CENTER+x+W*y;}
    static int x(int p) {return p%W-M;}
    static int y(int p) {return p/W-M;}
    static int radius(int p) {return Math.max(Math.abs(x(p)),Math.abs(y(p)));}
    static String pair(int p) {return "("+x(p)+","+y(p)+")";}
}
