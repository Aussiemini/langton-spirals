// At most three additions with all nine marks retained.
// A, O1, O2 still require two additions in the indicated high rows.
public class KeepNine30 {
    public static void main(String[] a)throws Exception {
        for(int ref:new int[]{0,2,3})LineSearch30.run(4,ref,3997,9,9);
    }
}
